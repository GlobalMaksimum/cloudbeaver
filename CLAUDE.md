# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

CloudBeaver Community Edition: a web database manager. Java/OSGi (Eclipse/Tycho) server built on the DBeaver platform, plus a TypeScript/React frontend talking to it over GraphQL.

## Build & run

The backend depends on sibling checkouts listed in `project.deps`: `../dbeaver`, `../dbeaver-common`, `../dbeaver-jdbc-libsql`. `deploy/build-backend.sh` clones them shallowly if they are missing. The Maven aggregator `server/product/aggregate/pom.xml` builds them together with this repo.

```bash
# Full build (backend + frontend + frontend tests), output in deploy/cloudbeaver/
cd deploy && ./build.sh            # or build-backend.sh / build-frontend.sh separately
cd deploy/cloudbeaver && ./run-server.sh   # server on http://localhost:8978/

# Backend only (what build-backend.sh runs)
cd server/product/aggregate && mvn clean verify -Dheadless-platform
```

Frontend (`webapp/`, Yarn 4 workspaces via Corepack, Node >= 22.15):

```bash
cd webapp && yarn install --immutable
cd packages/product-default
yarn build                                   # gql codegen + tsc -b
yarn bundle                                  # build + vite production bundle -> lib/
server=http://localhost:8978/ yarn dev       # dev server on :8080, proxies to backend

cd webapp
yarn test                                    # vitest across all packages (dbeaver-test wrapper)
yarn test packages/core-utils/src/foo.test.ts   # single file; vitest CLI args are passed through
yarn lint <files>                            # eslint; CI lints only files changed vs base branch
yarn validate-dependencies                   # checks package.json deps match imports
yarn check-license <files>                   # license header check (also a lefthook pre-commit hook)
yarn clear                                   # remove dist/lib build outputs
```

VSCode tasks "Build CE", "Run Backend CE", and "Run DevServer CE" do the same steps.

## Architecture

### Server (`server/`)
- `bundles/`: OSGi plugin bundles (`io.cloudbeaver.*`). `io.cloudbeaver.server` is the core web server/app model. Each `io.cloudbeaver.service.*` bundle is one API area.
- **GraphQL services**: a service bundle registers itself in `plugin.xml` under extension point `io.cloudbeaver.service`, pointing at a `WebServiceBinding*` class (extends `WebServiceBindingBase<DBWService*>`). That class loads the bundle's `schema/*.graphqls` and wires each query/mutation with `.dataFetcher("name", ...)` to the `DBWService*` interface implementation in `impl/`. Core schemas live in `bundles/io.cloudbeaver.server/schema/`.
- **Drivers**: each `server/drivers/<name>/pom.xml` is a Maven module whose JDBC jars get copied to `deploy/drivers/<deps.output.dir>`. To expose a new driver you need all of: the module in `server/drivers/pom.xml`; `<resource name="drivers/<dir>"/>`, `<bundle id="drivers.<x>">`, and `<driver id="<provider>:<driverId>"/>` entries in `bundles/io.cloudbeaver.resources.drivers.base/plugin.xml`. The driver/provider definitions themselves come from the DBeaver repo.
- `product/web-server`: the Tycho product definition. `product/aggregate`: the top-level build. `test/io.cloudbeaver.test.platform`: server tests (`CEAppStarter`, mock tests), run during `mvn verify`.
- `config/core`: default server config, copied to `deploy/cloudbeaver/conf`. `config/GlobalConfiguration/.dbeaver/data-sources.json`: the initial data sources.

### Frontend (`webapp/`)
- Monorepo: `packages/core-*` hold the framework and services, `packages/plugin-*` hold features, and `common-react` / `common-typescript` (`@dbeaver/*`) hold shared libs and tooling. `product-default` is the app entry. `product-default-impl` imports every plugin manifest and calls `bootstrap(...)`.
- **Plugin pattern**: every package has `src/index.ts` (imports `./module.js` and exports a `PluginManifest`), `src/module.ts` (`ModuleRegistry.add({ name, configure: sc => sc.addSingleton(...) })`), and services decorated with `@injectable(() => [deps...])` from `@cloudbeaver/core-di`. Plugin entry points extend `Bootstrap` and use `register()` / `load()` lifecycle hooks. UI is added through extension points (MenuService, ActionService, containers like `navigationTabsService.welcomeContainer`) rather than by editing core components. To add a plugin, use `yarn add-plugin`, register it in `product-default-impl`, and add it to the package's `package.json` deps.
- State is MobX (`mobx-react-lite` `observer` components). Lazy UI goes through `importLazyComponent`.
- **GraphQL client**: `.gql` operation files live in `packages/*/src/**` (mostly `core-sdk/src/queries`). `graphql-codegen` in `core-sdk` (`yarn gql:gen`) generates the typed SDK from the server schemas at `../server/bundles/*/schema/**/*.graphqls`. A server schema change therefore needs a frontend rebuild/codegen.
- Imports between local files use explicit `.js` extensions (ESM, `tsc -b` project references).
- Localization: each plugin has `src/locales/{en,fr,it,ru,vi,zh}.ts` registered through a `LocaleService` bootstrap. Add new keys to every locale file.
- `.ts`/`.tsx` files need the Apache license header block used throughout the repo (enforced by `check-license`).

The default branch is `devel`.

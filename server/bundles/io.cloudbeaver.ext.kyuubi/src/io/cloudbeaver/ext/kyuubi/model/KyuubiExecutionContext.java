/*
 * Copyright (C) 2026 GlobalMaksimum
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.cloudbeaver.ext.kyuubi.model;

import org.jkiss.code.NotNull;
import org.jkiss.code.Nullable;
import org.jkiss.dbeaver.DBException;
import org.jkiss.dbeaver.Log;
import org.jkiss.dbeaver.ext.generic.model.GenericCatalog;
import org.jkiss.dbeaver.ext.generic.model.GenericExecutionContext;
import org.jkiss.dbeaver.ext.generic.model.GenericSchema;
import org.jkiss.dbeaver.model.DBUtils;
import org.jkiss.dbeaver.model.exec.DBCCachedContextDefaults;
import org.jkiss.dbeaver.model.exec.DBCException;
import org.jkiss.dbeaver.model.exec.DBCExecutionPurpose;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCResultSet;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCSession;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCStatement;
import org.jkiss.dbeaver.model.impl.jdbc.JDBCRemoteInstance;
import org.jkiss.dbeaver.model.runtime.DBRProgressMonitor;
import org.jkiss.dbeaver.model.runtime.VoidProgressMonitor;
import org.jkiss.utils.CommonUtils;

import java.sql.SQLException;

/**
 * Spark has two levels of defaults, the current catalog and the current namespace in it. The generic context keeps
 * only one of them, so selecting iceberg + sales left the namespace unset. This context tracks both, reads them with
 * current_catalog() / current_database() and changes them together with USE catalog.namespace.
 */
public class KyuubiExecutionContext extends GenericExecutionContext {

    private static final Log log = Log.getLog(KyuubiExecutionContext.class);

    @Nullable
    private String activeCatalogName;
    @Nullable
    private String activeSchemaName;

    public KyuubiExecutionContext(@NotNull JDBCRemoteInstance instance, @NotNull String purpose) {
        super(instance, purpose);
    }

    @Override
    public boolean supportsCatalogChange() {
        return !CommonUtils.isEmpty(getDataSource().getCatalogs());
    }

    @Override
    public boolean supportsSchemaChange() {
        return true;
    }

    @Nullable
    @Override
    public GenericCatalog getDefaultCatalog() {
        if (CommonUtils.isEmpty(activeCatalogName)) {
            return super.getDefaultCatalog();
        }
        return getDataSource().getCatalog(activeCatalogName);
    }

    @Nullable
    @Override
    public GenericSchema getDefaultSchema() {
        GenericCatalog catalog = getDefaultCatalog();
        if (catalog == null || CommonUtils.isEmpty(activeSchemaName)) {
            return catalog == null ? super.getDefaultSchema() : null;
        }
        try {
            return catalog.getSchema(new VoidProgressMonitor(), activeSchemaName);
        } catch (DBException e) {
            log.debug("Cannot read namespace " + activeSchemaName + " of catalog " + catalog.getName(), e);
            return null;
        }
    }

    @Override
    public void setDefaultCatalog(
        @NotNull DBRProgressMonitor monitor,
        @NotNull GenericCatalog catalog,
        @Nullable GenericSchema schema
    ) throws DBCException {
        GenericCatalog oldCatalog = getDefaultCatalog();
        GenericSchema oldSchema = getDefaultSchema();
        String schemaName = schema == null ? null : schema.getName();
        use(monitor, catalog.getName(), schemaName);
        DBUtils.fireObjectSelectionChange(oldCatalog, catalog, this);
        DBUtils.fireObjectSelectionChange(oldSchema, schema, this);
    }

    @Override
    public void setDefaultSchema(@NotNull DBRProgressMonitor monitor, @Nullable GenericSchema schema) throws DBCException {
        if (schema == null) {
            return;
        }
        GenericCatalog catalog = schema.getCatalog();
        if (catalog == null) {
            super.setDefaultSchema(monitor, schema);
            return;
        }
        GenericSchema oldSchema = getDefaultSchema();
        GenericCatalog oldCatalog = getDefaultCatalog();
        use(monitor, catalog.getName(), schema.getName());
        DBUtils.fireObjectSelectionChange(oldCatalog, catalog, this);
        DBUtils.fireObjectSelectionChange(oldSchema, schema, this);
    }

    private void use(@NotNull DBRProgressMonitor monitor, @NotNull String catalog, @Nullable String schema) throws DBCException {
        // USE catalog.namespace changes both; USE catalog alone keeps Spark's default namespace of that catalog
        String target = DBUtils.getQuotedIdentifier(getDataSource(), catalog)
            + (CommonUtils.isEmpty(schema) ? "" : "." + DBUtils.getQuotedIdentifier(getDataSource(), schema));
        try (JDBCSession session = openSession(monitor, DBCExecutionPurpose.UTIL, "Set active catalog and namespace");
             JDBCStatement dbStat = session.createStatement()
        ) {
            dbStat.execute("USE " + target);
        } catch (SQLException e) {
            throw new DBCException(e, this);
        }
        activeCatalogName = catalog;
        activeSchemaName = CommonUtils.isEmpty(schema) ? null : schema;
    }

    @Override
    public void initDefaultsFrom(@NotNull DBRProgressMonitor monitor, @NotNull GenericExecutionContext context) throws DBCException {
        // A new editor context starts in the catalog and namespace of the context it is opened from
        if (context instanceof KyuubiExecutionContext source && !CommonUtils.isEmpty(source.activeCatalogName)) {
            use(monitor, source.activeCatalogName, source.activeSchemaName);
        } else {
            super.initDefaultsFrom(monitor, context);
        }
    }

    @Override
    public boolean refreshDefaults(@NotNull DBRProgressMonitor monitor, boolean useBootstrapSettings) throws DBException {
        boolean refreshed = super.refreshDefaults(monitor, useBootstrapSettings);
        try (JDBCSession session = openSession(monitor, DBCExecutionPurpose.META, "Read current catalog and namespace");
             JDBCStatement dbStat = session.createStatement();
             JDBCResultSet dbResult = dbStat.executeQuery("SELECT current_catalog(), current_database()")
        ) {
            if (dbResult != null && dbResult.next()) {
                String catalog = dbResult.getString(1);
                String schema = dbResult.getString(2);
                if (!CommonUtils.equalObjects(catalog, activeCatalogName) || !CommonUtils.equalObjects(schema, activeSchemaName)) {
                    activeCatalogName = CommonUtils.isEmpty(catalog) ? null : catalog;
                    activeSchemaName = CommonUtils.isEmpty(schema) ? null : schema;
                    refreshed = true;
                }
            }
        } catch (SQLException e) {
            log.debug("Cannot read the current Spark catalog", e);
        }
        return refreshed;
    }

    @NotNull
    @Override
    public DBCCachedContextDefaults getCachedDefault() {
        return new DBCCachedContextDefaults(activeCatalogName, activeSchemaName);
    }
}

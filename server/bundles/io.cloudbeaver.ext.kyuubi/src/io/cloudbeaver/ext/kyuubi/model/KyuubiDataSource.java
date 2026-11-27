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
import org.jkiss.dbeaver.ext.generic.model.GenericDataSource;
import org.jkiss.dbeaver.ext.generic.model.meta.GenericMetaModel;
import org.jkiss.dbeaver.ext.generic.model.meta.GenericMetaObject;
import org.jkiss.dbeaver.model.DBPDataSourceContainer;
import org.jkiss.dbeaver.model.exec.DBCException;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCDatabaseMetaData;
import org.jkiss.dbeaver.model.impl.jdbc.JDBCExecutionContext;
import org.jkiss.dbeaver.model.impl.jdbc.JDBCRemoteInstance;
import org.jkiss.dbeaver.model.runtime.DBRProgressMonitor;
import org.jkiss.dbeaver.model.sql.SQLDialect;
import org.jkiss.dbeaver.model.struct.DBSObjectFilter;
import org.jkiss.utils.CommonUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Kyuubi's Spark engine lists only the catalogs that Spark has already loaded (plus spark_catalog), and Spark loads
 * a catalog on its first use. On a fresh engine the Iceberg catalog would be missing from the navigator, so before
 * reading the catalog list this finds the configured catalogs (spark.sql.catalog.&lt;name&gt; in SET, plus the
 * "Catalogs" connection property) and loads each one with SHOW NAMESPACES.
 */
public class KyuubiDataSource extends GenericDataSource {

    private static final Log log = Log.getLog(KyuubiDataSource.class);

    /** Connection (provider) property: comma separated catalogs to show even when SET does not list them. */
    public static final String PROP_CATALOGS = "@kyuubi-catalogs@";
    private static final String DEFAULT_CATALOGS = "iceberg";

    private static final String SESSION_CATALOG = "spark_catalog";
    private static final Pattern CATALOG_KEY = Pattern.compile("^spark\\.sql\\.catalog\\.([^.]+)$");

    public KyuubiDataSource(
        @NotNull DBRProgressMonitor monitor,
        @NotNull DBPDataSourceContainer container,
        @NotNull GenericMetaModel metaModel,
        @NotNull SQLDialect dialect
    ) throws DBException {
        super(monitor, container, metaModel, dialect);
    }

    @Override
    protected JDBCExecutionContext createExecutionContext(@NotNull JDBCRemoteInstance instance, @NotNull String type) throws DBCException {
        return new KyuubiExecutionContext(instance, type);
    }

    @Override
    public List<String> getCatalogsNames(
        @NotNull DBRProgressMonitor monitor,
        @NotNull JDBCDatabaseMetaData metaData,
        GenericMetaObject catalogObject,
        @Nullable DBSObjectFilter catalogFilters
    ) throws DBException {
        Set<String> loaded = new LinkedHashSet<>();
        try {
            Connection connection = metaData.getConnection();
            for (String catalog : findConfiguredCatalogs(connection)) {
                monitor.subTask("Load catalog " + catalog);
                if (loadCatalog(connection, catalog)) {
                    loaded.add(catalog);
                }
            }
        } catch (SQLException e) {
            log.debug("Cannot discover Spark catalogs: " + e.getMessage());
        }

        List<String> names = new ArrayList<>(super.getCatalogsNames(monitor, metaData, catalogObject, catalogFilters));
        // Normally the loaded catalogs are in the driver's list now; add them anyway in case it was read elsewhere
        for (String catalog : loaded) {
            if (!names.contains(catalog) && (catalogFilters == null || catalogFilters.matches(catalog))) {
                names.add(catalog);
            }
        }
        return names;
    }

    private Set<String> findConfiguredCatalogs(@NotNull Connection connection) {
        Set<String> catalogs = new LinkedHashSet<>();
        String configured = getContainer().getConnectionConfiguration().getProviderProperty(PROP_CATALOGS);
        if (configured == null) {
            // Not set on the connection (e.g. created before this property existed): the plugin.xml default
            configured = DEFAULT_CATALOGS;
        }
        if (!CommonUtils.isEmptyTrimmed(configured)) {
            for (String catalog : configured.split(",")) {
                if (!catalog.isBlank()) {
                    catalogs.add(catalog.trim());
                }
            }
        }
        // Only the keys are used; Spark redacts secret values anyway
        try (Statement stat = connection.createStatement(); ResultSet rs = stat.executeQuery("SET")) {
            while (rs.next()) {
                Matcher matcher = CATALOG_KEY.matcher(CommonUtils.notEmpty(rs.getString(1)));
                if (matcher.matches()) {
                    catalogs.add(matcher.group(1));
                }
            }
        } catch (SQLException e) {
            log.debug("Cannot read the Spark configuration with SET: " + e.getMessage());
        }
        catalogs.remove(SESSION_CATALOG);
        return catalogs;
    }

    private static boolean loadCatalog(@NotNull Connection connection, @NotNull String catalog) {
        try (Statement stat = connection.createStatement();
             ResultSet rs = stat.executeQuery("SHOW NAMESPACES IN `" + catalog.replace("`", "``") + "`")) {
            // Only the side effect matters: Spark initializes the catalog
            return true;
        } catch (SQLException e) {
            log.debug("Cannot load Spark catalog '" + catalog + "': " + e.getMessage());
            return false;
        }
    }
}

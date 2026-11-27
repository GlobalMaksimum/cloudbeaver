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
import org.jkiss.dbeaver.ext.generic.model.GenericSQLDialect;
import org.jkiss.dbeaver.model.DBPIdentifierCase;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCDatabaseMetaData;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCSession;
import org.jkiss.dbeaver.model.impl.jdbc.JDBCDataSource;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Spark SQL 3.5 with the Apache Iceberg 1.12 SQL extensions (IcebergSparkSessionExtensions), as run by Kyuubi.
 * <p>
 * Spark (non-ANSI mode, the default) differs from the generic dialect mainly in its literals: identifiers are quoted
 * with backticks, while both single and double quotes delimit strings, and a backslash escapes inside strings.
 */
public class SparkSQLDialect extends GenericSQLDialect {

    public static final String SPARK_DIALECT_ID = "spark";

    private static final String[][] IDENTIFIER_QUOTES = {{"`", "`"}};
    private static final String[][] STRING_QUOTES = {{"'", "'"}, {"\"", "\""}};

    /** Statement words of Spark that the keyword list of the ANSI compliance page does not contain. */
    private static final String[] SPARK_EXTRA_KEYWORDS = {
        "CACHE", "UNCACHE", "REFRESH", "MSCK", "REPAIR", "ANALYZE", "COMPUTE", "STATISTICS", "NOSCAN",
        "TBLPROPERTIES", "OPTIONS", "DISTRIBUTE", "SORT", "CLUSTER", "LATERAL", "VIEW", "PIVOT", "UNPIVOT",
        "TABLESAMPLE", "OVERWRITE", "NAMESPACES", "CATALOGS", "IDENTIFIER"
    };

    /** Keywords of the Iceberg SQL extensions (IcebergSqlExtensions.g4, Spark 3.5). */
    private static final String[] ICEBERG_KEYWORDS = {
        "BRANCH", "TAG", "RETAIN", "RETENTION", "SNAPSHOT", "SNAPSHOTS", "WRITE", "ORDERED", "LOCALLY",
        "DISTRIBUTED", "UNORDERED", "IDENTIFIER", "FIELD", "FIELDS", "CALL", "VERSION", "DAYS", "HOURS",
        "MINUTES", "MONTHS", "NULLS", "FIRST", "LAST"
    };

    /** Iceberg partition transforms, used in PARTITIONED BY and ALTER TABLE ... PARTITION FIELD. */
    private static final String[] ICEBERG_TRANSFORMS = {
        "identity", "years", "months", "days", "hours", "bucket", "truncate"
    };

    /** Iceberg 1.12 stored procedures for Spark 3.5: CALL <catalog>.system.<procedure>(...). */
    private static final String[] ICEBERG_PROCEDURES = {
        "add_files", "ancestors_of", "cherrypick_snapshot", "compute_partition_stats", "compute_table_stats",
        "create_changelog_view", "expire_snapshots", "fast_forward", "migrate", "publish_changes", "register_table",
        "remove_orphan_files", "rewrite_data_files", "rewrite_manifests", "rewrite_position_delete_files",
        "rewrite_table_path", "rollback_to_snapshot", "rollback_to_timestamp", "set_current_snapshot", "snapshot"
    };

    /** Spark SQL 3.5 data types (VARIANT and the Iceberg v3 types need Spark 4). */
    private static final String[] SPARK_DATA_TYPES = {
        "BOOLEAN", "TINYINT", "BYTE", "SMALLINT", "SHORT", "INT", "INTEGER", "BIGINT", "LONG", "FLOAT", "REAL",
        "DOUBLE", "DECIMAL", "DEC", "NUMERIC", "STRING", "VARCHAR", "CHAR", "BINARY", "DATE", "TIMESTAMP",
        "TIMESTAMP_LTZ", "TIMESTAMP_NTZ", "INTERVAL", "ARRAY", "MAP", "STRUCT", "VOID"
    };

    private static final Set<String> RESERVED = Set.of(SparkSQLKeywords.RESERVED_KEYWORDS);

    public SparkSQLDialect() {
        super("Spark SQL", SPARK_DIALECT_ID);
        // The editor parses scripts before a connection exists, so the words are added here too
        addSparkWords();
    }

    @Override
    public void initDriverSettings(JDBCSession session, JDBCDataSource dataSource, JDBCDatabaseMetaData metaData) {
        super.initDriverSettings(session, dataSource, metaData);
        // The driver reports HiveServer2 keywords; put the Spark ones back on top of them
        addSparkWords();
    }

    @Override
    protected void loadDataTypesFromDatabase(JDBCDataSource dataSource) {
        super.loadDataTypesFromDatabase(dataSource);
        addDataTypes(Arrays.asList(SPARK_DATA_TYPES));
    }

    private void addSparkWords() {
        Set<String> functions = new HashSet<>();
        for (String function : SparkSQLKeywords.FUNCTIONS) {
            functions.add(function.toUpperCase(Locale.ENGLISH));
        }
        addSQLKeywords(Arrays.asList(SparkSQLKeywords.RESERVED_KEYWORDS));
        // A non-reserved keyword that is also a function (YEAR, LEFT, ...) stays a function
        addSQLKeywords(Arrays.stream(SparkSQLKeywords.NON_RESERVED_KEYWORDS).filter(k -> !functions.contains(k)).toList());
        addSQLKeywords(Arrays.asList(SPARK_EXTRA_KEYWORDS));
        addSQLKeywords(Arrays.asList(ICEBERG_KEYWORDS));
        addFunctions(upper(SparkSQLKeywords.FUNCTIONS));
        addFunctions(upper(ICEBERG_TRANSFORMS));
        addFunctions(upper(ICEBERG_PROCEDURES));
        addDataTypes(Arrays.asList(SPARK_DATA_TYPES));
    }

    private static List<String> upper(String[] words) {
        return Arrays.stream(words).map(w -> w.toUpperCase(Locale.ENGLISH)).toList();
    }

    @NotNull
    @Override
    public String[][] getIdentifierQuoteStrings() {
        return IDENTIFIER_QUOTES;
    }

    @NotNull
    @Override
    public String[][] getStringQuoteStrings() {
        return STRING_QUOTES;
    }

    @Override
    public char getStringEscapeCharacter() {
        return '\\';
    }

    /**
     * Spark accepts its non-reserved keywords and type names (name, type, timestamp, ...) as plain identifiers, so
     * only the ANSI reserved words and names with other characters are quoted. The base rule quotes every keyword,
     * which put backticks around common column names in result headers and generated SQL.
     */
    @Override
    public boolean mustBeQuoted(@NotNull String str, boolean forceCaseSensitive) {
        if (str.isEmpty()) {
            return false;
        }
        if (RESERVED.contains(str.toUpperCase(Locale.ENGLISH)) || !validIdentifierStart(str.charAt(0))) {
            return true;
        }
        for (int i = 1; i < str.length(); i++) {
            if (!validIdentifierPart(str.charAt(i), false)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean supportsAliasInSelect() {
        return true;
    }

    // Spark resolves identifiers case-insensitively and the catalogs store them in lower case
    @NotNull
    @Override
    public DBPIdentifierCase storesUnquotedCase() {
        return DBPIdentifierCase.LOWER;
    }

    @NotNull
    @Override
    public DBPIdentifierCase storesQuotedCase() {
        return DBPIdentifierCase.LOWER;
    }
}

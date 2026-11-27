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

/**
 * Spark SQL 3.5 word lists, generated from the Apache Spark v3.5.10 sources:
 * docs/sql-ref-ansi-compliance.md (keywords) and FunctionRegistry.scala (built-in functions).
 * Regenerate them from the new sources when the Spark version changes.
 */
final class SparkSQLKeywords {

    private SparkSQLKeywords() {
    }

    /** Keywords reserved in ANSI mode (74). */
    static final String[] RESERVED_KEYWORDS = {
        "ALL", "AND", "ANY", "AS", "AUTHORIZATION", "BOTH", "CASE", "CAST", "CHECK", "COLLATE", "COLUMN",
        "CONSTRAINT", "CREATE", "CROSS", "CURRENT_DATE", "CURRENT_TIME", "CURRENT_TIMESTAMP", "CURRENT_USER",
        "DISTINCT", "ELSE", "END", "ESCAPE", "EXCEPT", "FALSE", "FETCH", "FILTER", "FOR", "FOREIGN", "FROM", "FULL",
        "GRANT", "GROUP", "HAVING", "IN", "INNER", "INTERSECT", "INTO", "IS", "JOIN", "LATERAL", "LEADING", "LEFT",
        "NATURAL", "NOT", "NULL", "OFFSET", "ON", "ONLY", "OR", "ORDER", "OUTER", "OVERLAPS", "PERCENTILE_CONT",
        "PERCENTILE_DISC", "PRIMARY", "REFERENCES", "RIGHT", "SELECT", "SESSION_USER", "SOME", "TABLE", "THEN",
        "TIME", "TO", "TRAILING", "UNION", "UNIQUE", "UNKNOWN", "USER", "USING", "WHEN", "WHERE", "WITH", "WITHIN"
    };

    /** Keywords that are not reserved in ANSI mode (257). */
    static final String[] NON_RESERVED_KEYWORDS = {
        "ADD", "AFTER", "ALTER", "ALWAYS", "ANALYZE", "ANTI", "ANY_VALUE", "ARCHIVE", "ARRAY", "ASC", "AT",
        "BETWEEN", "BIGINT", "BINARY", "BOOLEAN", "BUCKET", "BUCKETS", "BY", "BYTE", "CACHE", "CASCADE", "CATALOG",
        "CATALOGS", "CHANGE", "CHAR", "CHARACTER", "CLEAR", "CLUSTER", "CLUSTERED", "CODEGEN", "COLLECTION",
        "COLUMNS", "COMMENT", "COMMIT", "COMPACT", "COMPACTIONS", "COMPUTE", "CONCATENATE", "COST", "CUBE",
        "CURRENT", "DATA", "DATABASE", "DATABASES", "DATE", "DATEADD", "DATEDIFF", "DATE_ADD", "DATE_DIFF", "DAY",
        "DAYOFYEAR", "DAYS", "DBPROPERTIES", "DEC", "DECIMAL", "DEFAULT", "DEFINED", "DELETE", "DELIMITED", "DESC",
        "DESCRIBE", "DFS", "DIRECTORIES", "DIRECTORY", "DISTRIBUTE", "DIV", "DOUBLE", "DROP", "ESCAPED", "EXCHANGE",
        "EXCLUDE", "EXISTS", "EXPLAIN", "EXPORT", "EXTENDED", "EXTERNAL", "EXTRACT", "FIELDS", "FILEFORMAT", "FIRST",
        "FLOAT", "FOLLOWING", "FORMAT", "FORMATTED", "FUNCTION", "FUNCTIONS", "GENERATED", "GLOBAL", "GROUPING",
        "HOUR", "HOURS", "IDENTIFIER", "IF", "IGNORE", "ILIKE", "IMPORT", "INCLUDE", "INDEX", "INDEXES", "INPATH",
        "INPUTFORMAT", "INSERT", "INT", "INTEGER", "INTERVAL", "ITEMS", "KEYS", "LAST", "LAZY", "LIKE", "LIMIT",
        "LINES", "LIST", "LOAD", "LOCAL", "LOCATION", "LOCK", "LOCKS", "LOGICAL", "LONG", "MACRO", "MAP", "MATCHED",
        "MERGE", "MICROSECOND", "MICROSECONDS", "MILLISECOND", "MILLISECONDS", "MINUS", "MINUTE", "MINUTES", "MONTH",
        "MONTHS", "MSCK", "NAME", "NAMESPACE", "NAMESPACES", "NANOSECOND", "NANOSECONDS", "NO", "NULLS", "NUMERIC",
        "OF", "OPTION", "OPTIONS", "OUT", "OUTPUTFORMAT", "OVER", "OVERLAY", "OVERWRITE", "PARTITION", "PARTITIONED",
        "PARTITIONS", "PERCENT", "PIVOT", "PLACING", "POSITION", "PRECEDING", "PRINCIPALS", "PROPERTIES", "PURGE",
        "QUARTER", "QUERY", "RANGE", "REAL", "RECORDREADER", "RECORDWRITER", "RECOVER", "REDUCE", "REFRESH",
        "REGEXP", "RENAME", "REPAIR", "REPEATABLE", "REPLACE", "RESET", "RESPECT", "RESTRICT", "REVOKE", "RLIKE",
        "ROLE", "ROLES", "ROLLBACK", "ROLLUP", "ROW", "ROWS", "SCHEMA", "SCHEMAS", "SECOND", "SECONDS", "SEMI",
        "SEPARATED", "SERDE", "SERDEPROPERTIES", "SET", "SETS", "SHORT", "SHOW", "SKEWED", "SMALLINT", "SORT",
        "SORTED", "SOURCE", "START", "STATISTICS", "STORED", "STRATIFY", "STRING", "STRUCT", "SUBSTR", "SUBSTRING",
        "SYNC", "SYSTEM_TIME", "SYSTEM_VERSION", "TABLES", "TABLESAMPLE", "TARGET", "TBLPROPERTIES", "TEMP",
        "TEMPORARY", "TERMINATED", "TIMESTAMP", "TIMESTAMPADD", "TIMESTAMPDIFF", "TIMESTAMP_LTZ", "TIMESTAMP_NTZ",
        "TINYINT", "TOUCH", "TRANSACTION", "TRANSACTIONS", "TRANSFORM", "TRIM", "TRUE", "TRUNCATE", "TRY_CAST",
        "TYPE", "UNARCHIVE", "UNBOUNDED", "UNCACHE", "UNLOCK", "UNPIVOT", "UNSET", "UPDATE", "USE", "VALUES",
        "VARCHAR", "VERSION", "VIEW", "VIEWS", "VOID", "WEEK", "WEEKS", "WINDOW", "X", "YEAR", "YEARS", "ZONE"
    };

    /** Built-in functions (402). */
    static final String[] FUNCTIONS = {
        "abs", "acos", "acosh", "add_months", "aes_decrypt", "aes_encrypt", "aggregate", "and", "any", "any_value",
        "approx_count_distinct", "approx_percentile", "array", "array_agg", "array_append", "array_compact",
        "array_contains", "array_distinct", "array_except", "array_insert", "array_intersect", "array_join",
        "array_max", "array_min", "array_position", "array_prepend", "array_remove", "array_repeat", "array_size",
        "array_sort", "array_union", "arrays_overlap", "arrays_zip", "ascii", "asin", "asinh", "assert_true", "atan",
        "atan2", "atanh", "avg", "base64", "bin", "bit_and", "bit_count", "bit_get", "bit_length", "bit_or",
        "bit_xor", "bitmap_bit_position", "bitmap_bucket_number", "bitmap_construct_agg", "bitmap_count",
        "bitmap_or_agg", "bool_and", "bool_or", "bround", "btrim", "cardinality", "cast", "cbrt", "ceil", "ceiling",
        "char", "char_length", "character_length", "chr", "coalesce", "collect_list", "collect_set", "concat",
        "concat_ws", "contains", "conv", "convert_timezone", "corr", "cos", "cosh", "cot", "count", "count_if",
        "count_min_sketch", "covar_pop", "covar_samp", "crc32", "csc", "cume_dist", "curdate", "current_catalog",
        "current_database", "current_date", "current_schema", "current_timestamp", "current_timezone",
        "current_user", "date_add", "date_diff", "date_format", "date_from_unix_date", "date_part", "date_sub",
        "date_trunc", "dateadd", "datediff", "datepart", "day", "dayofmonth", "dayofweek", "dayofyear", "decode",
        "degrees", "dense_rank", "div", "e", "element_at", "elt", "encode", "endswith", "equal_null", "every",
        "exists", "exp", "explode", "explode_outer", "expm1", "extract", "factorial", "filter", "find_in_set",
        "first", "first_value", "flatten", "floor", "forall", "format_number", "format_string", "from_csv",
        "from_json", "from_unixtime", "from_utc_timestamp", "get", "get_json_object", "getbit", "greatest",
        "grouping", "grouping_id", "hash", "hex", "histogram_numeric", "hll_sketch_agg", "hll_sketch_estimate",
        "hll_union", "hll_union_agg", "hour", "hypot", "if", "ifnull", "ilike", "in", "initcap", "inline",
        "inline_outer", "input_file_block_length", "input_file_block_start", "input_file_name", "instr", "isnan",
        "isnotnull", "isnull", "java_method", "json_array_length", "json_object_keys", "json_tuple", "kurtosis",
        "lag", "last", "last_day", "last_value", "lcase", "lead", "least", "left", "len", "length", "levenshtein",
        "like", "ln", "localtimestamp", "locate", "log", "log10", "log1p", "log2", "lower", "lpad", "ltrim",
        "luhn_check", "make_date", "make_dt_interval", "make_interval", "make_timestamp", "make_timestamp_ltz",
        "make_timestamp_ntz", "make_ym_interval", "map", "map_concat", "map_contains_key", "map_entries",
        "map_filter", "map_from_arrays", "map_from_entries", "map_keys", "map_values", "map_zip_with", "mask", "max",
        "max_by", "md5", "mean", "median", "min", "min_by", "minute", "mod", "mode", "monotonically_increasing_id",
        "month", "months_between", "named_struct", "nanvl", "negative", "next_day", "not", "now", "nth_value",
        "ntile", "nullif", "nvl", "nvl2", "octet_length", "or", "overlay", "parse_url", "percent_rank", "percentile",
        "percentile_approx", "pi", "pmod", "posexplode", "posexplode_outer", "position", "positive", "pow", "power",
        "printf", "quarter", "radians", "raise_error", "rand", "randn", "random", "range", "rank", "reduce",
        "reflect", "regexp", "regexp_count", "regexp_extract", "regexp_extract_all", "regexp_instr", "regexp_like",
        "regexp_replace", "regexp_substr", "regr_avgx", "regr_avgy", "regr_count", "regr_intercept", "regr_r2",
        "regr_slope", "regr_sxx", "regr_sxy", "regr_syy", "repeat", "replace", "reverse", "right", "rint", "rlike",
        "round", "row_number", "rpad", "rtrim", "schema_of_csv", "schema_of_json", "sec", "second", "sentences",
        "sequence", "session_window", "sha", "sha1", "sha2", "shiftleft", "shiftright", "shiftrightunsigned",
        "shuffle", "sign", "signum", "sin", "sinh", "size", "skewness", "slice", "some", "sort_array", "soundex",
        "space", "spark_partition_id", "split", "split_part", "sqrt", "stack", "startswith", "std", "stddev",
        "stddev_pop", "stddev_samp", "str_to_map", "substr", "substring", "substring_index", "sum", "tan", "tanh",
        "timestamp_micros", "timestamp_millis", "timestamp_seconds", "to_binary", "to_char", "to_csv", "to_date",
        "to_json", "to_number", "to_timestamp", "to_timestamp_ltz", "to_timestamp_ntz", "to_unix_timestamp",
        "to_utc_timestamp", "to_varchar", "transform", "transform_keys", "transform_values", "translate", "trim",
        "trunc", "try_add", "try_aes_decrypt", "try_avg", "try_divide", "try_element_at", "try_multiply",
        "try_subtract", "try_sum", "try_to_binary", "try_to_number", "try_to_timestamp", "typeof", "ucase",
        "unbase64", "unhex", "unix_date", "unix_micros", "unix_millis", "unix_seconds", "unix_timestamp", "upper",
        "url_decode", "url_encode", "user", "uuid", "var_pop", "var_samp", "variance", "version", "weekday",
        "weekofyear", "when", "width_bucket", "window", "window_time", "xpath", "xpath_boolean", "xpath_double",
        "xpath_float", "xpath_int", "xpath_long", "xpath_number", "xpath_short", "xpath_string", "xxhash64", "year",
        "zip_with"
    };
}

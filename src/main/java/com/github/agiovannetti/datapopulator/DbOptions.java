package com.github.agiovannetti.datapopulator;


import org.apache.commons.lang3.StringUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class DbOptions {


//    public final DatabaseMetaData metadata;
    public final Connection connection;
    public final String catalogPattern;
    public final String schemaPattern;
    public final String tableNamePattern;

    /**
     * If set, ignore {@link #tableNamePattern} and {@link #excludeTableNamePattern}; case insensitive
     */
    public final Set<String> tablesToProcess;
    public final Pattern excludeTableNamePattern;

    DbOptions(
                 Connection connection,
                 String catalogPattern,
                 String schemaPattern,
                 String tableNamePattern,
                 String excludeTableNamePattern,
                 Set<String> tablesToProcess) {
        this.connection = connection;
        this.catalogPattern = catalogPattern;
        this.schemaPattern = schemaPattern;
        if (tablesToProcess==null || tablesToProcess.isEmpty()) {
            this.tablesToProcess = null;
            this.tableNamePattern = tableNamePattern;
            if (StringUtils.isNotEmpty(excludeTableNamePattern)) {
                this.excludeTableNamePattern = Pattern.compile(excludeTableNamePattern, Pattern.CASE_INSENSITIVE);
            } else {
                this.excludeTableNamePattern = null;
            }
        } else {
            this.tablesToProcess = tablesToProcess.stream().map(String::toLowerCase).collect(Collectors.toSet());
            this.tableNamePattern = null;
            this.excludeTableNamePattern = null;
        }
//        this.metadata = connection.getMetaData();
    }


    public static class Builder {
        Connection connection;
        String catalogPattern;
        String schemaPattern;
        String tableNamePattern;
        String excludeTableNamePattern;


        Set<String> tablesToProcess;
        Builder(Connection connection){
            if (connection==null) throw new RuntimeException("Connection is null");
            this.connection = connection;
        }
        public static Builder instance(Connection connection) {return new Builder(connection);}



        /**
         * regex syntax
         * @param excludeTableNamePattern
         * @return
         */
        public Builder setExcludeTableNamePattern(String excludeTableNamePattern) {
            this.excludeTableNamePattern = excludeTableNamePattern;
            return this;
        }

        /**
         * SQL LIKE syntax
         * @param catalogPattern
         * @return
         */
        public Builder setCatalogPattern(String catalogPattern) {
            this.catalogPattern = catalogPattern;
            return this;
        }

        /**
         * SQL LIKE syntax
         * @param schemaPattern
         * @return
         */
        public Builder setSchemaPattern(String schemaPattern) {
            this.schemaPattern = schemaPattern;
            return this;
        }

        /**
         * SQL LIKE syntax
         * @param tableNamePattern
         * @return
         */
        public Builder setTableNamePattern(String tableNamePattern) {
            this.tableNamePattern = tableNamePattern;
            return this;
        }

        /**
         * Processs only these tables
         * @see {@link DbOptions#tablesToProcess}
         */
        public void setTablesToProcess(Set<String> tablesToProcess) {
            this.tablesToProcess = tablesToProcess;
        }

        public DbOptions build() throws SQLException {
            return new DbOptions(connection,catalogPattern,schemaPattern,tableNamePattern, excludeTableNamePattern,tablesToProcess);
        }
    }
}

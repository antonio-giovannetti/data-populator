package com.github.agiovannetti.datapopulator.metadata.dto;

import java.io.Serializable;

public class UniqueConstraint implements Serializable {
    public static class UniqueInfoRaw {
        public String indexName;
        public String columnName;

        public UniqueInfoRaw(String indexName, String columnName) {
            this.indexName = indexName;
            this.columnName = columnName;
        }
    }
    public final String name;
    public final ColumnMetaData[] columns;
    public final boolean isAllPk;

    public UniqueConstraint(String name, ColumnMetaData[] columns, boolean isAllPk) {
        this.name = name;
        this.columns = columns;
        this.isAllPk = isAllPk;
    }
}

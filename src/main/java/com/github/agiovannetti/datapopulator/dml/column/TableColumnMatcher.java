package com.github.agiovannetti.datapopulator.dml.column;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;

public class TableColumnMatcher implements ColumnMatcher {
    private String tableName;
    private String columnName;

    public TableColumnMatcher(String tableName, String columnName) {
        this.tableName = tableName;
        this.columnName = columnName;
    }

    @Override
    public int matches(TableMetaData tableMetaData, ColumnMetaData columnMetaData) {
        if (tableMetaData.tInfo.tableName.equalsIgnoreCase(tableName) &&
                columnMetaData.getColumnName().equalsIgnoreCase(columnName)) return 1;
        return 0;
    }
}

package com.github.agiovannetti.datapopulator.dml.column;

import com.github.agiovannetti.datapopulator.dml.table.TableMatcher;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;

public interface ColumnMatcher extends TableMatcher {
    int matches(TableMetaData tableMetaData, ColumnMetaData columnMetaData);
}

package com.github.agiovannetti.datapopulator.dml.column.pk;

import com.github.agiovannetti.datapopulator.FeedOptions;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;

import java.sql.SQLException;
import java.util.Map;

public interface IPkGenerator {
    Map<ColumnMetaData, Object> generate(FeedOptions feedOptions) throws SQLException;
}

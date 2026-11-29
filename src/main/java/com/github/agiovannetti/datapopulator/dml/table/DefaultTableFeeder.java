package com.github.agiovannetti.datapopulator.dml.table;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import org.apache.commons.lang3.math.NumberUtils;

import java.sql.SQLException;
import java.util.Map;

public class DefaultTableFeeder extends AbstractTableFeeder {


//    public DefaultTableFeeder(FeedOptions feedOptions, TableMetaData tableMetaData, Connection connection) {
//        super(feedOptions, tableMetaData, connection);
//    }

    @Override
    protected int matches(TableMetaData tableMetaData) {
        return NumberUtils.INTEGER_ONE;
    }

    @Override
    public Map<ColumnMetaData, Object> insertRow() throws SQLException {
        return doInsertRow(connection);
    }
}

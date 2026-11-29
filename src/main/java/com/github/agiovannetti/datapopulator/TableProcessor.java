package com.github.agiovannetti.datapopulator;

import com.github.agiovannetti.datapopulator.dml.table.AbstractTableFeeder;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TableProcessor {
    public static final Logger logger = LoggerFactory.getLogger(TableProcessor.class);
    private final TableMetaData tableMetaData;

    public TableProcessor(TableMetaData t) {
        this.tableMetaData = t;
    }

    private Map<ColumnMetaData, Object> insertRow(AbstractTableFeeder feeder) throws SQLException {
        return feeder.insertRow();
    }


    public Map<ColumnMetaData, Object> insertRow(FeedOptions feedOptions, Connection connection, StringBuilder undo, AbstractDbDriver dbDriver) throws SQLException {
        AbstractTableFeeder feeder = AbstractTableFeeder.findFeeder(feedOptions, tableMetaData, connection, undo,dbDriver);
        return insertRow(feeder);
    }

    public List<Map<ColumnMetaData, Object>> process(FeedOptions feedOptions, Connection connection, StringBuilder undo, AbstractDbDriver dbDriver) throws SQLException {
//        if (tableMetaData.isProcessed()) return null;
        AbstractTableFeeder feeder = AbstractTableFeeder.findFeeder(feedOptions, tableMetaData, connection, undo,dbDriver);
        Integer rowsToCreate = AbstractTableFeeder.findRowNumberByTable(feedOptions, tableMetaData);
        rowsToCreate = rowsToCreate==null ? feedOptions.rowsToCreate : rowsToCreate;
        List<Map<ColumnMetaData, Object>> res = new ArrayList<>();
        logger.debug("Populating {} rows for table {}", rowsToCreate, tableMetaData.tInfo);
        for (int i = 0; i < rowsToCreate; i++) {
            if (tableMetaData.getRowsWritten()>=rowsToCreate) break;
            logger.trace("Populating row {}/{}", i+1,rowsToCreate);
            Map<ColumnMetaData, Object> r = insertRow(feeder);
            res.add(r);
        }
//        tableMetaData.setProcessed();
        return res;
    }
}

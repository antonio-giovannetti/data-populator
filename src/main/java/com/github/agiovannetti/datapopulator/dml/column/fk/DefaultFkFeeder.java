package com.github.agiovannetti.datapopulator.dml.column.fk;

import com.github.agiovannetti.datapopulator.FeedOptions;
import com.github.agiovannetti.datapopulator.TableProcessor;
import com.github.agiovannetti.datapopulator.dml.SQLSelectUtils;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.UniqueConstraint;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;

public class DefaultFkFeeder extends IFkFeeder {

    private final FeedOptions options;
    private boolean isUnique = false;

    public DefaultFkFeeder(FeedOptions options,TableMetaData tableMetaData, FkMetaData fkMetaData) {
        super(tableMetaData,fkMetaData);
        Set<UniqueConstraint> uqs = tableMetaData.uniqueConstraints;
        Set<ColumnMetaData[]> fkcols = fkMetaData.columnMetaData;
        if (uqs!=null)
        for (UniqueConstraint uq: uqs) {
            for (ColumnMetaData ucd: uq.columns) {
                for (ColumnMetaData[] fkcol: fkcols) {
                    if (fkcol[1]==ucd) isUnique=true;
                }
            }
        }
        this.options = options;

    }

    @Override
    public Map<ColumnMetaData, Object> generateValues(Connection connection, StringBuilder undo, AbstractDbDriver dbDriver) throws SQLException {
        if (isUnique) return generateValues(connection,undo,dbDriver, FeedOptions.FkStrategy.FORCE_INSERT);
        return generateValues(connection,undo,dbDriver,options.fkStrategy);
    }

    private void populateFkValue(Map<ColumnMetaData, Object> values) {
        Set<ColumnMetaData[]> fkcols = fkMetaData.columnMetaData;
        for (ColumnMetaData[] fkcol: fkcols) {
            Object v1 = values.get(fkcol[0]);
            values.put(fkcol[1],v1);
        }
    }

    public Map<ColumnMetaData, Object> generateValues(Connection connection, StringBuilder undo, AbstractDbDriver dbDriver, FeedOptions.FkStrategy fkStrategy) throws SQLException {
        Map<ColumnMetaData, Object> v = null;
        switch (fkStrategy) {
            case FORCE_INSERT:
                v = new TableProcessor(fkMetaData.parentTable).insertRow(options, connection, undo, dbDriver);
//                v = TableDataPopulator.insertRow(fkMetaData.parentTable, options, connection, undo, dbDriver);
                break;
            case USE_EXISTING_ELSE_ERROR:
                v = SQLSelectUtils.randomRecord(connection, fkMetaData.parentTable, fkMetaData.columnMetaData,dbDriver);
                if (v == null) {
                    throw new RuntimeException("Empty fk table " + fkMetaData.parentTable.tInfo.toSql());
                }
                break;
            case USE_EXISTING_ELSE_INSERT:
                v = SQLSelectUtils.randomRecord(connection, fkMetaData.parentTable, fkMetaData.columnMetaData,dbDriver);
                if (v == null) {
                    v = new TableProcessor(fkMetaData.parentTable).insertRow(options, connection, undo, dbDriver);
                }
                break;
        }
        if (v==null) v = SQLSelectUtils.randomRecord(connection, fkMetaData.parentTable, fkMetaData.columnMetaData,dbDriver);
        populateFkValue(v);
        return v;
    }
}

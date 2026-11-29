package com.github.agiovannetti.datapopulator.dml.column.fk;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

public abstract class IFkFeeder {

    protected final FkMetaData fkMetaData;
    protected final TableMetaData tableMetaData;

    public IFkFeeder(TableMetaData tableMetaData,FkMetaData fkMetaData) {
        this.tableMetaData = tableMetaData;
        this.fkMetaData = fkMetaData;
    }

    /**
     *
     * @return
     */
    public boolean matches(TableMetaData tableMetaData, FkMetaData fkMetaData) {
        return true;
    };
    public abstract Map<ColumnMetaData,Object> generateValues(Connection connection, StringBuilder undo, AbstractDbDriver dbDriver) throws SQLException;
    // public abstract Map<ColumnMetaData,Object> generateValues(Connection connection, StringBuilder undo, AbstractDbDriver dbDriver, FeedOptions.FkStrategy fkStrategy) throws SQLException;
}

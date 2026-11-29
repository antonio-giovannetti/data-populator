package com.github.agiovannetti.datapopulator.dml.column.pk;

import com.github.agiovannetti.datapopulator.dml.column.RandomColumnFeeder;
import com.github.agiovannetti.datapopulator.FeedOptions;
import com.github.agiovannetti.datapopulator.dml.SQLSelectUtils;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class CommonPkGenerator implements IPkGenerator{
    private final Connection connection;
    private final TableMetaData tableMetaData;
    private final Set<ColumnMetaData> ignore;
    private final AbstractDbDriver dbDriver;

    public CommonPkGenerator(Connection connection, TableMetaData tableMetaData, Set<ColumnMetaData> ignore, AbstractDbDriver dbDriver) {
        this.tableMetaData = tableMetaData;
        this.connection = connection;
        this.ignore = ignore;
        this.dbDriver = dbDriver;
    }
    private Map<ColumnMetaData, Object> generateAutoincrement() throws SQLException {
        Map<ColumnMetaData, Object> out = new HashMap<>();
        for (ColumnMetaData cd : tableMetaData.pks){
            if (ignore.contains(cd)) continue;
            if (cd.getSqlType() == Types.BIGINT || cd.getSqlType() == Types.INTEGER) {
                int mv = SQLSelectUtils.generateMaxValue(connection, tableMetaData, cd, dbDriver);
                if (cd.getSqlType() == Types.BIGINT) {
                    out.put(cd, Long.valueOf(mv + 1));
                }
                if (cd.getSqlType() == Types.INTEGER) {
                    out.put(cd, mv + 1);
                }
            } else {
                out.put(cd, doGeneratePolling(cd));
            }
        }
        return out;
    }


    private Object doGeneratePolling(ColumnMetaData columnMetaData) throws SQLException {
        Object o = null;
        boolean exists = true;
        while (exists) {
            o = RandomColumnFeeder.random(columnMetaData,tableMetaData, dbDriver);
            exists = SQLSelectUtils.testExisting(connection, tableMetaData, Collections.singletonMap(columnMetaData,o),dbDriver);
        }
        return o;
    }

    private Map<ColumnMetaData, Object> generatePolling() throws SQLException{
        Map<ColumnMetaData, Object> out = new HashMap<>();
        for (ColumnMetaData cd : tableMetaData.pks){
            if (ignore.contains(cd)) continue;
            out.put(cd, doGeneratePolling(cd));
        }
        return out;
    }

    public Map<ColumnMetaData, Object> generate(FeedOptions feedOptions) throws SQLException {
        if (FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT.equals(feedOptions.pkGenerationStrategy)) return  generateAutoincrement();
        if (FeedOptions.PK_GENERATION_STRATEGY.POLLING.equals(feedOptions.pkGenerationStrategy)) return  generatePolling();
        return null;
    }
}

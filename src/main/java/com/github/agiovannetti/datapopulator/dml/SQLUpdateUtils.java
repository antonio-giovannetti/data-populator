package com.github.agiovannetti.datapopulator.dml;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import com.github.agiovannetti.datapopulator.misc.LogUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import java.sql.*;
import java.util.*;

public class SQLUpdateUtils {
    public static final Logger logger = LoggerFactory.getLogger(SQLUpdateUtils.class);

    public static String generateQueryParamPlaceholder(int cols){
        return StringUtils.rightPad("", cols*2-1, "?,");
    }

    public static String generateInsert(TableMetaData tableMetaData, Set<ColumnMetaData> exclude, AbstractDbDriver dbDriver) {
        StringBuilder sb = new StringBuilder();
        sb.append("INSERT INTO ").append(dbDriver.generateTableSqlFragment(tableMetaData.tInfo)).append(" (");
        int colLen = tableMetaData.columns.length;
        for (int i = 0; i < tableMetaData.columns.length; i++) {
            ColumnMetaData col = tableMetaData.columns[i];
            if (exclude.contains(col)) {
                colLen--;
                continue;
            }
            if (i - tableMetaData.columns.length + colLen !=0) sb.append(", ");
            sb.append(dbDriver.generateColumnSqlFragment(col));
        }
        sb.append(") VALUES (");
        sb.append(generateQueryParamPlaceholder(colLen));
        sb.append(")");
        return sb.toString();
    }

    public static void generateRevertScriptNoPk(TableMetaData tableMetaData, Map<ColumnMetaData, Object> values, StringBuilder undo,
                                                Connection connection, AbstractDbDriver dbDriver) throws SQLException{
        StringBuilder prep = new StringBuilder();
        prep.append("DELETE FROM ").append(dbDriver.generateTableSqlFragment(tableMetaData.tInfo)).append(" WHERE ");
        undo.append(prep);
        int i=0;
        List<Object> lvalues = new ArrayList<>();
        for (Map.Entry<ColumnMetaData, Object> e: values.entrySet()) {
            if (i!=0) {
                prep.append(" AND ");
                undo.append(" AND ");
            }
            prep.append(dbDriver.generateColumnSqlFragment(e.getKey())).append("=?");
            undo.append(dbDriver.generateColumnSqlFragment(e.getKey())).append("=").append(e.getValue());
            lvalues.add(e.getValue());
            i++;
        }
        undo.append(";\n");
        PreparedStatement stmt = connection.prepareStatement(prep.toString());
        i=0;
        for (Object v :lvalues) {
            stmt.setObject(i+1,v);
            i++;
        }
//        System.out.printf("Prepared undo statement: %s\n",stmt.toString());
    }

    public static void logRevertScript(ResultSet rsKeys, TableMetaData tableMetaData,
                                       Map<ColumnMetaData, Object> values, StringBuilder undo,
                                       Connection connection, AbstractDbDriver dbDriver) throws SQLException {
        ResultSetMetaData rsMeta = rsKeys.getMetaData();
        if (rsMeta.getColumnCount()==0) {
            // TODO: implement
            // generateRevertScriptNoPk(tableMetaData,values,undo, connection,dbDriver);
            return;
        }
        StringBuilder prep = new StringBuilder();
        prep.append("DELETE FROM ").append(dbDriver.generateTableSqlFragment(tableMetaData.tInfo)).append(" WHERE ");
        undo.append(prep);
        for (int i =0;i<rsMeta.getColumnCount();i++) {
            if (i!=0) prep.append(" AND ");
            prep.append(rsMeta.getColumnName(i+1)).append("=?");
        }
        Object[] params = new Object[rsMeta.getColumnCount()];
        while (rsKeys.next()) {
            LogUtils.printResultsetCurrentRow(Level.TRACE, logger,"Generated keys", rsKeys);
            for (int i =0;i<rsMeta.getColumnCount();i++) {
                if (i!=0) undo.append(" AND ");
                Object v = rsKeys.getObject(i+1);
                undo.append(rsMeta.getColumnName(i+1)).append("='").append(v).append('\'');
                params[i] = v;
            }
        }
        undo.append(";\n");
        PreparedStatement stmt = connection.prepareStatement(prep.toString());
        for (int i =0;i<rsMeta.getColumnCount();i++) {
            stmt.setObject(i+1,params[i]);
        }
//        System.out.printf("Prepared undo statement: %s\n",stmt.toString());

    }



}

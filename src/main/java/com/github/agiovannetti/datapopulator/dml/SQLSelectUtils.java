package com.github.agiovannetti.datapopulator.dml;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class SQLSelectUtils {
    public static final Logger logger = LoggerFactory.getLogger(SQLSelectUtils.class);

    public static String generateQueryParamPlaceholder(int cols){
        return StringUtils.rightPad("", cols*2-1, "?,");
    }

    /** MAX of the column, 0 when the table is empty. */
    public static long generateMaxValue(Connection connection, TableMetaData tableMetaData, ColumnMetaData columnMetaData, AbstractDbDriver dbDriver) throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT MAX(").append(dbDriver.generateColumnSqlFragment(columnMetaData)).append(") FROM ")
                .append(dbDriver.generateTableSqlFragment(tableMetaData.tInfo));
        ResultSet rs = connection.createStatement().executeQuery(sb.toString());
        rs.next();
        long count = rs.getLong(1);
        rs.close();
        return count;
    }



    public static Map<ColumnMetaData, Object> randomRecord(Connection connection, TableMetaData tableMetaData, Set<ColumnMetaData[]> columnMetaDatas, AbstractDbDriver dbDriver) throws SQLException {
        String sql  = String.format("SELECT count(1) FROM %s",dbDriver.generateTableSqlFragment(tableMetaData.tInfo));
        ResultSet rs = connection.createStatement().executeQuery(sql);
        rs.next();
        int count = rs.getInt(1);
        rs.close();
        if (count==0) {
            return null;
        }
        int rr = RandomUtils.nextInt(0,count);
        logger.trace("Selecting random record {} from table {}: total: {}",rr,tableMetaData.tInfo.toString(),count );
        Map<ColumnMetaData, Object> out = new HashMap<>();
        int i=1;
        for (ColumnMetaData[] cds: columnMetaDatas) {
            rs = connection.prepareStatement(generateSelect(tableMetaData, 1, rr,new ColumnMetaData[]{cds[0]},dbDriver)).executeQuery();
            rs.next();
            Object pkFound = rs.getObject(i);
            logger.trace("Selected record {}->{} from table {}: total: {}",rr,pkFound,tableMetaData.tInfo.toString(),count );
            out.put(cds[0],pkFound);
            rs.close();
            i++;
        }

        return out;
    }

    public static String generateSelect(TableMetaData tableMetaData, Integer limit, Integer offset, ColumnMetaData[] columnMetaData,AbstractDbDriver dbDriver) {

        StringBuilder sb = new StringBuilder("SELECT ");
        if (ArrayUtils.isEmpty(columnMetaData)) {
            sb.append(" *");
        } else {
            for (int i = 0; i < columnMetaData.length; i++) {
                if (i!=0) sb.append(", ");
                sb.append(dbDriver.generateColumnSqlFragment(columnMetaData[i]));
            }
        }
        sb.append(" FROM ").append(dbDriver.generateTableSqlFragment(tableMetaData.tInfo));
        dbDriver.insertLimitOffsetClause(sb,limit, offset);

        return sb.toString();
    }

    public static boolean testExisting(Connection connection, TableMetaData tableMetaData, Map<ColumnMetaData, Object> values, AbstractDbDriver dbDriver)  throws SQLException{
        if (values==null || values.isEmpty()) return false;
        StringBuilder sb = new StringBuilder("SELECT * FROM ").append(dbDriver.generateTableSqlFragment(tableMetaData.tInfo)).append(" WHERE ");
        int i = 1;
        List<Object> _values = new ArrayList<>();
        for (Map.Entry<ColumnMetaData, Object> e:values.entrySet()) {
            if (i!=1) sb.append(" AND ");
            sb.append(e.getKey().getColumnName()).append("=?");
            _values.add(e.getValue());
            i++;
        }

            PreparedStatement st = connection.prepareStatement(sb.toString());
        try {
            i = 1;
            for (Object o : _values) {
                st.setObject(i++, o);
            }
            System.out.printf("=================test existing: Executing query: %s%n", sb);
            ResultSet rs = st.executeQuery();
            boolean o = rs.next();
            rs.close();
            return o;
        } finally {
            st.close();
        }
    }

    public static <T> T firstNotExisting(Connection connection, TableMetaData tableMetaData, ColumnMetaData columnMetaData, AbstractDbDriver dbDriver, T[] values)  throws SQLException{
        StringBuilder sb = new StringBuilder("SELECT count(*)  FROM ").append(dbDriver.generateTableSqlFragment(tableMetaData.tInfo)).append(" WHERE ")
                .append(columnMetaData.getColumnName()).append(" = ?");
        PreparedStatement st = connection.prepareStatement(sb.toString());
        for (T v: values) {
            st.setObject(1,v);
            try  (ResultSet rs = st.executeQuery()) {
                rs.next();
                if (NumberUtils.LONG_ZERO.equals(rs.getLong(1))) {
                    return v;
                }
            }
        }
        return null;
    }



    }

package com.github.agiovannetti.datapopulator.misc;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.event.Level;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LogUtils {

    public static void printResultsetCurrentRow(Level level,Logger logger,String prefix,ResultSet rs) throws SQLException {
        printResultset(level,logger, prefix, rs,null,true);
    }

    public static void printResultsetCurrentRow(Level level,Logger logger,String prefix,ResultSet rs, String[] skipColumns) throws SQLException {
        printResultset(level,logger, prefix, rs,skipColumns,true);
    }

    public static void printResultset(Level level,Logger logger,String prefix,ResultSet rs) throws SQLException {
        printResultset(level,logger, prefix, rs,null);
    }

    public static void printResultset(Level level,Logger logger,String prefix,ResultSet rs,String[] skipColumns) throws SQLException {
        printResultset(level,logger,prefix,rs,skipColumns,false);
    }
    public static void printResultset(Level level,Logger logger, String prefix, ResultSet rs, String[] skipColumns, boolean currentRow) throws SQLException {
        if (Level.INFO.equals(level) && !logger.isInfoEnabled()) return;
        if (Level.TRACE.equals(level) && !logger.isTraceEnabled()) return;
        if (Level.WARN.equals(level) && !logger.isWarnEnabled()) return;
        if (Level.DEBUG.equals(level) && !logger.isDebugEnabled()) return;
        if (Level.ERROR.equals(level) && !logger.isErrorEnabled()) return;
        final int maxColSize=50;
        ResultSetMetaData rsmeta = rs.getMetaData();
        int cc = rsmeta.getColumnCount();
        int ccSkipped = cc;
        String[] colnames = new String[cc];
        int[] colSizes = new int[cc];
//        sb.append(StringUtils.rightPad(StringUtils.EMPTY,cc*maxColSize,"=")).append("\n");
//        String cellFmt="|%s.%-"+maxColSize+"s";
        for (int i = 1; i <= cc; i++) {
            String colName = rsmeta.getColumnName(i);
            if (ArrayUtils.contains(skipColumns,colName)) {
                ccSkipped--;
                continue;
            }
            int idx = i-(cc-ccSkipped);
            colnames[idx-1] = colName;
            colSizes[idx-1] = Math.min(maxColSize,colName.length());
//            sb.append(String.format(cellFmt,idx,StringUtils.abbreviate(colName,maxColSize)));
        }
//        sb.append("\n").append(StringUtils.rightPad(StringUtils.EMPTY,cc*maxColSize,"=")).append("\n");
        List<String[]> rows = new ArrayList<>();
        while (currentRow || rs.next()) {
            String[] row = new String[ccSkipped];
            for (int i = 1; i <= ccSkipped; i++) {
                Object v = rs.getObject(colnames[i-1]);
                row[i-1] = v!=null ? v.toString() : StringUtils.EMPTY;
                colSizes[i-1] = Math.max(colSizes[i-1],row[i-1].length());
                colSizes[i-1] = Math.min(colSizes[i-1],maxColSize);
//                sb.append(String.format(cellFmt,i,
//                        StringUtils.abbreviate(v!=null ? v.toString() : StringUtils.EMPTY,maxColSize)));
            }
            rows.add(row);
            if (currentRow) break;
//            sb.append("\n");

        }
        int hSize = Arrays.stream(colSizes).map(i -> i+2).sum();
        StringBuilder sb = new StringBuilder();
        sb.append(prefix).append('\n');
        sb.append(StringUtils.rightPad(StringUtils.EMPTY,hSize+2,"=")).append("\n");
        for (int i = 0; i < ccSkipped; i++) {
            int colSize = colSizes[i];
            String cellFmt="|%s.%-"+colSize+"s";
            sb.append(String.format(cellFmt,i+1,colnames[i]));
        }
        sb.append("\n").append(StringUtils.rightPad(StringUtils.EMPTY,hSize+2,"=")).append("\n");
        for (String[] row : rows) {
            for (int i = 0; i < ccSkipped; i++) {
                int colSize = colSizes[i];
                String cellFmt="|%s.%-"+colSize+"s";
                sb.append(String.format(cellFmt,i+1,StringUtils.abbreviate(row[i],maxColSize)));
            }
            sb.append('\n');
        }

        logger.info(sb.toString() );

    }


    private void findColumns(DatabaseMetaData databaseMetaData) throws SQLException {
//        databaseMetaData.getColumns()

    }


}

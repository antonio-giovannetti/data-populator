package com.github.agiovannetti.datapopulator.utils;


import com.github.agiovannetti.datapopulator.DbOptions;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.MetadataReader;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public abstract class ExportTable {

    protected abstract boolean directFilter();

    public enum DBMS {H2,ORACLE;}

    public enum FORMAT {PLAIN_SQL,LIQUIBASE;}
    public static final Logger logger = java.util.logging.Logger.getLogger(ExportTable.class.getCanonicalName());
    private static final SimpleDateFormat DATE_FORMAT_ORACLE = new SimpleDateFormat("dd-MM-yyyy");
    private static final SimpleDateFormat DATE_FORMAT_H2 = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat DATE_TIME_FORMAT_ORACLE = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    private static final SimpleDateFormat DATE_TIME_FORMAT_H2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private static class ColData{
        String name;
        int type;

        public ColData(String colName, int columnType) {
            this.name = colName;
            this.type=columnType;
        }

    }

    private static final String[] KEYS = {"url", "username", "password"};
    private static final String COMMA=",";

    private TableMetaHolder TABLEMETAHOLDER = new TableMetaHolder();
    private Set<Pattern> filterTables = new HashSet<>();
    private Set<Pattern> filterParentTables = new HashSet<>();
    private Set<FkMetaData> filterFKParent = new HashSet<>();
    private Set<FkMetaData> filterFKChild = new HashSet<>();

    public ExportTable(MetadataReader metadataReader)  {
        init(metadataReader.getTableMap());
    }

    public ExportTable(Connection srcConn) throws Exception {
        init(srcConn);
    }
    public ExportTable(Map<String, TableMetaData> metadata )  {
        init(metadata );
    }


    private void init(Map<String, TableMetaData> metadata) {
        if (metadata==null) throw new RuntimeException("Metadata not provided!!!!!");
        for (Map.Entry<String, TableMetaData> e :  metadata.entrySet()) {
            TABLEMETAHOLDER.addTableMeta(e.getValue());
        }
    }
    private void init(Connection srcConnection) throws SQLException {
        DbOptions.Builder opt = DbOptions.Builder.instance(srcConnection);
        MetadataReader mdReader = new MetadataReader(opt.build());
        init(mdReader.getTableMap());

    }

    private static String formatDateForOracle(Object val) {
        String ts = DATE_FORMAT_ORACLE.format(val);
        return String.format("TO_DATE('%s','DD-MM-YYYY')", ts);
    }

    private static String formatDateForH2(Object val) {
        String ts = DATE_FORMAT_H2.format(val);
        return String.format("'%s'", ts);

    }



    private static String formatDateTimeForOracle(Object val) {
        String ts = DATE_TIME_FORMAT_ORACLE.format(val);
        return String.format("TO_DATE('%s','DD-MM-YYYY HH24:MI:SS')", ts);
    }

    private static String formatDateTimeForH2(Object val) {
        String ts = DATE_TIME_FORMAT_H2.format(val);
        return String.format("'%s'", ts);

    }

    private static String formatCLobForOracle(Clob val) {
        //String s = null;
        try {
            // s = IOUtils.toString(val.getCharacterStream());
            String sb = Base64.getEncoder().encodeToString(IOUtils.toByteArray(val.getAsciiStream(), 100));
            return String.format("utl_raw.cast_to_varchar2(utl_encode.base64_decode(utl_raw.cast_to_raw('%s')))",sb);
        } catch (Exception e) {
        }
        return String.format("TO_CLOB('%s')",val.toString());
    }

    private static String formatCLobForH2(Clob val) {
        String s = null;
        try {
            s = IOUtils.toString(val.getCharacterStream());
            return String.format("'%s'", s.replaceAll("'","''"));
        } catch (Exception e) {
        }
        return String.format("'%s'", val.toString());
    }

    private void doGenerateDump(TableMetaHolder.TableMetaBean tmb, Connection srcConnection, Connection destConnection, boolean dryRun) throws Exception {
        TableMetaData tm = tmb.getTableMeta();
        String fromTable = tm.tInfo.tableName;
        String pkCol = tm.pks[0].getColumnName();
        String query = String.format("select * from %s where %s=?",
                fromTable, pkCol);
        PreparedStatement sourceStmt = srcConnection.prepareStatement(query);
        List<ColData> metadataList = new ArrayList<>();
        PreparedStatement stmtDest = null;
        String insertSql = null;
        int cc = 0;
        StringBuilder cols = new StringBuilder();
        for (Object id : tmb.ids) {
            sourceStmt.setObject(1, id);
            sourceStmt.execute();
            try (ResultSet sourceRs = sourceStmt.getResultSet()) {
                if (metadataList.isEmpty()) {
                    ResultSetMetaData md = sourceRs.getMetaData();
                    cc = md.getColumnCount();
                    for (int i = 1; i <= cc; i++) {
                        String colName = md.getColumnName(i);
                        if (cols.length() != 0) cols.append(COMMA);
                        cols.append(colName);
                        metadataList.add(new ColData(colName, md.getColumnType(i)));
                    }
                    insertSql = String.format("insert into %s (%s) values(%s)", fromTable, cols, generateQueryParamPlaceholder(cc));
                    if (!dryRun) stmtDest = destConnection.prepareStatement(insertSql);
                }
                while (sourceRs.next()) {
                    int i = 0;
                    if (!dryRun)
                    for (ColData col : metadataList) {
                        i++;
                        Object val = sourceRs.getObject(i);
                        if (Types.CLOB==col.type) {
                            stmtDest.setClob(i, ((Clob)val).getCharacterStream());
                        } else {
                            stmtDest.setObject(i, val);
                        }

                    }
                    try{
                        if (!dryRun) stmtDest.execute();
                    } catch (Exception e) {
                        e.printStackTrace();
                        tmb.ids.remove(id);
                        logger.log(Level.SEVERE,"Error in " + insertSql);
                    }
                }
            }

        }
    }

    private void doGenerateInsert(TableMetaHolder.TableMetaBean tmb, StringBuilder sb, DBMS dbms, FORMAT format,Connection srcConnection) throws Exception {
        TableMetaData tm = tmb.getTableMeta();
        String fromTable = tm.tInfo.tableName;
        String pkCol = tm.pks[0].getColumnName();
        String query = String.format("select * from %s where %s=?",
                fromTable, pkCol);
        PreparedStatement stmt = srcConnection.prepareStatement(query);
        List<ColData> metadataList = new ArrayList<>();
        StringBuilder cols = new StringBuilder();
        int cc = 0;
        Function<Clob, String> fmtClob = null;
        Function<Object, String> fmtDate = null;
        Function<Object, String> fmtDateTime = null;
        switch (dbms) {
            case ORACLE:
                fmtClob = ExportTable::formatCLobForOracle;
                fmtDate = ExportTable::formatDateForOracle;
                fmtDateTime = ExportTable::formatDateTimeForOracle;
                break;
            case H2:
                fmtClob = ExportTable::formatCLobForH2;
                fmtDate = ExportTable::formatDateForH2;
                fmtDateTime = ExportTable::formatDateTimeForH2;
                break;
        }

        for (Object id: tmb.ids) {
            stmt.setObject(1, id);
            stmt.execute();
            try (ResultSet rs=stmt.getResultSet()){
                if (metadataList.isEmpty()) {
                    ResultSetMetaData md = rs.getMetaData();
                    cc = md.getColumnCount();
                    for (int i = 1; i <= cc; i++) {
                        String colName = md.getColumnName(i);
                        if (cols.length() != 0) cols.append(COMMA);
                        cols.append(colName);
                        metadataList.add(new ColData(colName, md.getColumnType(i)));
                    }
                }
                StringBuilder values = new StringBuilder();
                while (rs.next()) {
                    int i = 0;
                    for (ColData col:metadataList) {
                        i++;
                        if (values.length() != 0) values.append(COMMA);
                        Object val = rs.getObject(i);
                        if (val == null) {
                            values.append((String) null);
                        } else {
                            int type = col.type;
                            switch (type) {
                                case Types.CLOB:
                                case Types.VARBINARY:
                                case Types.BINARY:
                                case Types.BLOB:
                                    values.append(fmtClob.apply((Clob) val));
                                    break;
                                case Types.TIMESTAMP:
                                    // RRRR-MM-DD HH24:MI:SS
                                    values.append(fmtDateTime.apply(val));
                                    break;
                                case Types.DATE:
                                    values.append(fmtDate.apply(val));
                                    break;
                                case Types.VARCHAR:
                                    values.append(String.format("'%s'", val.toString().replace("'","''")));
                                    break;
                                default:
                                    values.append(val);
                            }
                        }
                    }
                    if (format==FORMAT.LIQUIBASE) sb.append("\t\t");
                    String insert = String.format("insert into %s (%s)\n\t\t\t values(%s);\n", fromTable, cols, values);
                    sb.append(insert);
                    values.setLength(0);
                }


            } catch (Exception e) {

            }

        }
    }



    private StringBuilder generateScript(DBMS dbms, Object[] idMovs, FORMAT format, Connection srcConnection)  {
        final StringBuilder sb = new StringBuilder();
        if (format==FORMAT.LIQUIBASE) {
            sb.append("<changeSet id=\"pk_").append(StringUtils.join(idMovs, '_')).append("\" author=\"AUTO_GENERATED\" ignore=\"false\" dbms=\"");
            sb.append(dbms.name().toLowerCase()).append("\">");
            sb.append("\n\t<sql>\n");
        }
        List<String> deleteCommands = new ArrayList<>();
        TABLEMETAHOLDER.tableStream().forEach(tmb -> {
            if (!tmb.isGenerated()) {
                try {
                    generateInsert(tmb,sb,deleteCommands,dbms,format,srcConnection);

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });
        if (format==FORMAT.LIQUIBASE) {
            sb.append("\t</sql>");
            sb.append("\n\t<rollback>\n");
        } else {
            sb.append("\t");
        }
        Collections.reverse(deleteCommands);
        for (String d:deleteCommands) {
            sb.append(d);
        }
        if (format==FORMAT.LIQUIBASE) {
            sb.append("\t</rollback>");
            sb.append("\n</changeSet>");
        }
        return sb;
    }

    private void generateDump(TableMetaHolder.TableMetaBean tmb, List<String> deleteCommands, FORMAT format, Connection srcConnection,Connection destConnection, boolean dryRun) throws Exception {
        if (tmb.isGenerated()) return;
        TableMetaData tm = tmb.getTableMeta();
        logger.log(Level.INFO,"Generate dump for table {0}",tm.tInfo);
        if (!tm.fks.isEmpty()) {
            for (FkMetaData fk : tm.fks) {
                if (isSkippedFkParent(fk)) continue;
                if (tm != fk.parentTable) {
                    logger.log(Level.FINE,"Generate dump for parentTable {0} of {1}",new Object[]{fk.parentTable.tInfo, fk.toString()});
                    generateDump(TABLEMETAHOLDER.getTable(fk.parentTable.tInfo.tableName), deleteCommands, format, srcConnection,destConnection, dryRun);
                }
            }
        }
//        if (!isSkipped(tm.tInfo.tableName)) {
            generateDelete(tmb, deleteCommands,format);
            List<Object> values = tmb.ids;
            if (!values.isEmpty()) {
                logger.log(Level.INFO,"Generating {0} insert for table {1}:{2}", new Object[]{tmb.ids.size(), tm.tInfo, tmb.ids});
                doGenerateDump(tmb,srcConnection, destConnection, dryRun);
            } else {
                logger.log(Level.WARNING,"No records for table {0}", tm.tInfo);
            }
            tmb.setGenerated(true);
//        }
    }

    private void generateInsert(TableMetaHolder.TableMetaBean tmb, StringBuilder sb, List<String> deleteCommands, DBMS dbms, FORMAT format, Connection srcConnection) throws Exception {
        if (tmb.isGenerated()) return;

        TableMetaData tm = tmb.getTableMeta();
        if (!tm.fks.isEmpty()) {
            for (FkMetaData fk : tm.fks) {
                if (tm != fk.parentTable) {
                    generateInsert(TABLEMETAHOLDER.getTable(fk.parentTable.tInfo.tableName), sb, deleteCommands,dbms, format,srcConnection);
                }
            }
        }
        generateDelete(tmb, deleteCommands,format);
        List<Object> values = tmb.ids;
        if (!values.isEmpty()) {
            logger.log(Level.INFO,"Generating {0} insert for table {1}:{2}", new Object[]{tmb.ids.size(), tm.tInfo, tmb.ids});
            doGenerateInsert(tmb,sb, dbms,format,srcConnection);
        }
        tmb.setGenerated(true);
    }

    private void generateDelete(TableMetaHolder.TableMetaBean tmb, List<String> deleteCommands, FORMAT format) throws Exception {
        TableMetaData tm = tmb.getTableMeta();
        if (tm.pks.length==0 || tmb.ids.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        String fromTable = tm.tInfo.tableName;
        String pkCol = tm.pks[0].getColumnName();
        String queryTemplate = null;
        if (FORMAT.PLAIN_SQL.equals(format)) {
            sb.append("-- -- ========== Delete SQL for ").append(fromTable).append("\n");
            queryTemplate = String.format("-- delete from %s where %s=",
                    fromTable, pkCol);
        } else {
            queryTemplate = String.format("\t\tdelete from %s where %s=",
                    fromTable, pkCol);
        }
        Iterator<Object> itr = new LinkedList<>(tmb.ids).descendingIterator();
        while(itr.hasNext()) {
            Object id = itr.next();
            sb.append(queryTemplate).append(id).append(";\n");
        }
        deleteCommands.add(sb.toString());
    }



    private boolean isSkipped(String tableName) {
        boolean out = filterTables.stream().anyMatch(p ->
                p.matcher(tableName).matches());
        out = this.directFilter() ? out : !out;
        if (out) {
//            logger.log(Level.FINEST,"Skipped table:{0}", tableName);
        }
        return out;
    }

    private boolean isSkippedFkParent(FkMetaData fk) {
        boolean out = filterFKParent.contains(fk);
        out = this.directFilter() ? out : !out;
        if (out) {
            logger.log(Level.FINEST,"Skipped fk parent:{0}", fk);
        }
        return out;
    }

    private boolean isSkippedFkChild(FkMetaData fk) {
        boolean out = filterFKChild.contains(fk);
        out = this.directFilter() ? out : !out;
        if (out) {
            logger.log(Level.FINEST,"Skipped fk child:{0}", fk);
        }
        return out;
    }

    private boolean isParentSkipped(String tableName) {
        return filterParentTables.stream().anyMatch(p ->
                p.matcher(tableName).matches());
    }


    public static String generateQueryParamPlaceholder(int cols) {
        return StringUtils.rightPad("", cols * 2 - 1, "?,");
    }


    private Map<Object, Object> loadSelfParentIds(String query, List<Object> values, Connection srcConnection) throws SQLException {
        PreparedStatement pstmt = srcConnection.prepareStatement(query);
        Map<Object, Object> out = new HashMap<>();
        int index = 1;
        for (Object o : values) {
            pstmt.setObject(index++, o); // or whatever it applies
        }
        pstmt.execute();
        try (ResultSet rs = pstmt.getResultSet())  {
            while (rs.next()) {
                Object pk = rs.getObject(1);
                Object fk = rs.getObject(2);
                out.put(pk, fk);
            }
        }
        return out;
    }


    private Set<Object> loadIds(String query, List<Object> values, Connection srcConnection) throws SQLException {
        PreparedStatement pstmt = srcConnection.prepareStatement(query);
        int index = 1;
        for (Object o : values) {
            pstmt.setObject(index++, o); // or whatever it applies
        }
        pstmt.execute();
        Set<Object> res = new HashSet<>();
        try(ResultSet rs = pstmt.getResultSet()){
            while (rs.next()) {
                Object val = rs.getObject(1);
                if (val != null) {
                    res.add(val);
                }
            }
        }
        return res;
    }

    private void fillTable(TableMetaHolder.TableMetaBean parent,Connection srcConnection) {
        List<Object> values = parent.ids;
        if (values.isEmpty()) return;
//        if (isSkipped(parent.tableMeta.tInfo.tableName)) return;
        logger.log(Level.INFO,"Processing table {0}", parent.tableMeta.tInfo.tableName);
        fillHierarchy(parent,srcConnection);
        TABLEMETAHOLDER.tableStream().forEach(tmbChild -> {
            TableMetaData tmChild = tmbChild.tableMeta;
//            if (!isSkipped(tmbChild.tableMeta.tInfo.tableName)) {
                fillHierarchy(tmbChild,srcConnection);
                if (tmChild.fks!=null) {
                    for (FkMetaData fk: tmChild.fks) {
                        if (isSkippedFkChild(fk)) continue;
                        if (fk.parentTable==parent.tableMeta) {
                            String fkCol = fk.columnMetaData.iterator().next()[1].getColumnName();
                            String fromTable = tmChild.tInfo.tableName;
                            String pkCol = tmChild.pks[0].getColumnName();
                            String query = String.format("select %s from %s where %s in (%s)",
                                    pkCol, fromTable, fkCol, generateQueryParamPlaceholder(values.size()));
                            logger.log(Level.FINE,"REV Subquery: {0}, ids:{1}", new Object[]{query, StringUtils.join(values, ',')});
                            try {
                                Set<Object> ids = loadIds(query, values,srcConnection);
                                if (!tmbChild.ids.containsAll(ids)) {
                                    logger.log(Level.FINE,"REV Subquery add ids {0} for table {1}", new Object[]{StringUtils.join(ids, ','), fromTable});

                                    tmbChild.addIds(ids);
                                    fillTable(tmbChild,srcConnection);
//                                    if (tParent.isSelfParent()) {
//                                        fillChildren(parent);
//                                    }

                                }
                            } catch (Exception e) {

                            }
                        }

                    }
                }

//            }



        });
        TableMetaData tParent = parent.tableMeta;

        if (tParent.fks!=null) {
            for (FkMetaData fk: tParent.fks) {
//                if (isSkipped(fk.parentTable.tInfo.tableName)) { continue;}
                if (isSkippedFkParent(fk)) { continue;}
                TableMetaHolder.TableMetaBean tmbChild = TABLEMETAHOLDER.getTable(fk.parentTable.tInfo.tableName);
                TableMetaData tmChild = tmbChild.tableMeta;
                String pkCol = fk.columnMetaData.iterator().next()[1].getColumnName();
                String fromTable = tParent.tInfo.tableName;
                String fkCol = tParent.pks[0].getColumnName();

                String query = String.format("select %s from %s where %s in (%s)",
                        pkCol, fromTable, fkCol, generateQueryParamPlaceholder(values.size()));
                logger.log(Level.FINE,"DIR Subquery: {0}, ids:{1}", new Object[]{query, StringUtils.join(values, ',')});
                try {
                    Set<Object> ids = loadIds(query, values,srcConnection);
                    if (!tmbChild.ids.containsAll(ids)) {
                        logger.log(Level.FINE,"DIR Subquery add ids {0} for table {1}", new Object[]{StringUtils.join(ids, ','), fk.parentTable.tInfo.tableName});
                        tmbChild.addIds(ids);
                        fillTable(tmbChild,srcConnection);
//                                    if (tParent.isSelfParent()) {
//                                        fillChildren(parent);
//                                    }

                    }
                } catch (Exception e) {

                }
            }
        }




    }

    private void checkSelfParents(Connection srcConnection) {
        TABLEMETAHOLDER.tableStream().filter(tmb -> tmb.getTableMeta().isSelfParent())
                .forEach(tmb -> fillHierarchy(tmb,srcConnection));
    }

    public void fillHierarchy(TableMetaHolder.TableMetaBean tmb,Connection srcConnection) {
        if (!tmb.tableMeta.isSelfParent() || tmb.ids.isEmpty()) return;
        logger.log(Level.FINE,"Sorting ids for self-referencing table:{0}", tmb.tableMeta.tInfo);
        TableMetaData tm = tmb.getTableMeta();
        FkMetaData selfFk = tm.getSelfFK();
        ColumnMetaData[] col = selfFk.columnMetaData.iterator().next();
        String pkCol = col[0].getColumnName();
        String fkCol = col[1].getColumnName();
        String fromTable = tm.tInfo.tableName;
        String whereCol = tm.pks[0].getColumnName();
        int origSize = tmb.ids.size();
        try {
            Set<Object> _keys = null;
            boolean newIds = false;
            do {
                newIds = false;
                String query = String.format("select distinct %s,%s from %s where %s in (%s)",
                        pkCol, fkCol, fromTable, whereCol, generateQueryParamPlaceholder(tmb.ids.size()));
                Map<Object, Object> _ids = loadSelfParentIds(query,tmb.ids,srcConnection);
                _keys = _ids.keySet();
                for (Map.Entry<Object, Object> e :_ids.entrySet()) {
                    Object k = e.getKey();
                    Object v = e.getValue();
                    if (v!=null && !tmb.ids.contains(v)) {
                        int idx = tmb.ids.indexOf(k);
                        if (idx!=-1) {
                            tmb.ids.add(idx,v);
                        } else {
                            tmb.ids.add(v);
                        }
                        newIds=true;
                    }
                }

            } while (newIds);


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

//        tmb.ids = new LinkedHashSet<>(newValues);
        if (origSize!=tmb.ids.size()) {
            fillTable(tmb,srcConnection);
        }
//        System.out.printf("===========Self FK Subquery:%s,ids:%s\n", query, StringUtils.join(values, ','));

    }

    public StringBuilder createScript(Object[] pks, String tableName,  DBMS dbms, FORMAT format, Connection srcConnection) throws Exception {
        Set<Object> targetSet = new TreeSet<>(Arrays.asList(pks));
        TableMetaHolder.TableMetaBean tm = TABLEMETAHOLDER.getTable(tableName);
        tm.addIds(targetSet);
//            doFillPks(tm);
        fillTable(tm,srcConnection);
        checkSelfParents(srcConnection);
        TABLEMETAHOLDER.tableStream().forEach(tmb -> {
            if (!tmb.ids.isEmpty()) {
                logger.log(Level.FINE,"Found ids: {0} for table {1}",new Object[]{tmb.ids,tmb.tableMeta.tInfo});
            }
        });
        return generateScript(dbms,pks,format,srcConnection);
    }

    public ExportTable addIds(DumpInfo dumpInfo){
        if (dumpInfo!=null)  {
            Set<Object> targetSet = new TreeSet<>(Arrays.asList(dumpInfo.pks));
            TableMetaHolder.TableMetaBean tm = TABLEMETAHOLDER.getTable(dumpInfo.tableName);
            if (tm==null) throw new RuntimeException("Cannot find table " + dumpInfo.tableName);
            this.filterTable(dumpInfo.tableName);
            tm.addIds(targetSet);
        }
        return this;
    }

    /**
     *
     * @param destConnection
     * @param deleteFormat Format of delete/undo commands
     * @return Delete commands for inserted rows
     * @throws Exception
     */
    public StringBuilder dump(Connection srcConnection,Connection destConnection, FORMAT deleteFormat, boolean dryRun) throws Exception {

        if(destConnection==null) throw new RuntimeException("destConnection unspecified");
//            doFillPks(tm);
        TABLEMETAHOLDER.tableStream().forEach(tmb -> {
            fillTable(tmb,srcConnection);
        });

        checkSelfParents(srcConnection);
        List<String> deleteCommands = new ArrayList<>();
        TABLEMETAHOLDER.tableStream().forEach(tmb -> {
//            if (!tmb.isGenerated()) {
                try {
                    generateDump(tmb,deleteCommands,deleteFormat,srcConnection, destConnection,dryRun);

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
//            }

        });
        StringBuilder out = new StringBuilder();
        Collections.reverse(deleteCommands);
        for (String d:deleteCommands) {
            out.append(d);
        }
        return out ;
    }


    public ExportTable filterFk(String table, String column, boolean child) {
        TableMetaHolder.TableMetaBean tm = TABLEMETAHOLDER.getTable(table);
        if (tm != null) {
            for (FkMetaData fk : tm.getTableMeta().fks) {
                if (fk.columnMetaData.iterator().next()[1].getColumnName().equalsIgnoreCase(column)) {
                    if (child) filterFKChild.add(fk);
                    else filterFKParent.add(fk);
                    return this;
                }
            }
        }
        throw new RuntimeException(String.format("Cannot find fk for %s.%s", table, column));
    }



    public ExportTable filterTable(String table) {
        return this.filterTable(table, false);
    }

    public ExportTable filterTable(String table, boolean regexp) {
        if (regexp) return filterTable(Pattern.compile(table));
        return filterTable(Pattern.compile(Pattern.quote(table)));
    }

    public ExportTable filterTable(Pattern pattern) {
        filterTables.add(pattern);
        return this;
    }

    private ExportTable filterParentTable(String table) {
        return this.filterParentTable(table, false);
    }


    private ExportTable filterParentTable(String table, boolean regexp) {
        if (regexp) return filterParentTable(Pattern.compile(table));
        return filterParentTable(Pattern.compile(Pattern.quote(table)));
    }

    private ExportTable filterParentTable(Pattern pattern) {
        filterParentTables.add(pattern);
        return this;
    }

    public Map<String, List<Object>> fillGeneratedIds() {
        Map<String, List<Object>> r = TABLEMETAHOLDER.tableStream().filter(tm -> !tm.ids.isEmpty())
                .collect(Collectors.toMap(tm2 -> tm2.tableMeta.tInfo.toString(), tm2 -> tm2.ids));
        return r;
    }

}

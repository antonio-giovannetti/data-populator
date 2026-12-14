package com.github.agiovannetti.datapopulator.metadata.parser;

import com.github.agiovannetti.datapopulator.misc.LogUtils;
import com.github.agiovannetti.datapopulator.DbOptions;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.UniqueConstraint;
import org.apache.commons.lang3.NotImplementedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MetadataReader {
    public static final Logger logger = LoggerFactory.getLogger(MetadataReader.class);
    private AbstractDbDriver dbDriver;
    protected DbOptions options;
//    private DatabaseMetaData metadata;
    private MetadataAdapter metadata;
    public AbstractDbDriver getDbDriver() {
        return dbDriver;
    }
    // indexed bt name lowercase
    Map<String, TableMetaData> tableMap = new HashMap<>();


    private void init() throws SQLException {
        ServiceLoader<AbstractDbDriver> drivers = ServiceLoader.load(AbstractDbDriver.class);
        DatabaseMetaData _md = options.connection.getMetaData();
        for (AbstractDbDriver d:drivers) {
            System.out.printf("Available db driver: %s\n",d);
            if (d.matches(_md)) {
                dbDriver = d;
                break;
            }
        }
        if (dbDriver ==null) {
            throw new NotImplementedException("No suitable driver for " + metadata.getDatabaseProductName());
        }
        dbDriver.init(options);
        this.metadata = dbDriver.getMetadataAdapter();

    }

    public MetadataReader(DbOptions dbOptions) throws SQLException {
        this.options = dbOptions;
        init();
        logger.info("Parser class {}",getClass().getName() );
        initMetadata();
    }

    public void logTableData(Map<String, TableMetaData> tableMap) {
        StringBuilder sb = new StringBuilder();
        for (TableMetaData td : tableMap.values()) {
            sb.append(String.format("\nTable %s, %s columns, %s fks:\n", td.tInfo, td.columns.length, td.fks.size()));
            for (ColumnMetaData cd : td.columns) {
                sb.append(String.format("\t%s\n", cd.toString()));
            }
            if (td.uniqueConstraints != null)
                for (UniqueConstraint uq : td.uniqueConstraints) {
                    String cols = Arrays.stream(uq.columns).map(u -> u.getColumnName()).collect(Collectors.joining(","));
                    sb.append(String.format("\tUnique: %s, pk: %s, cols:%s\n", uq.name, uq.isAllPk, cols));
                }
//            System.out.printf("Table %s, %s columns, %s cols:\n", td.tableName, td.columns.length, td.fks.size());
            if (td.fks!=null)
                for (FkMetaData fk : td.fks) {
                    int i = 0;
                    sb.append(String.format("\tFK, Parent table:%s\n", fk.parentTable.tInfo));
                    for (ColumnMetaData[] cd : fk.columnMetaData) {
                        sb.append(String.format("\t\tFK %s -> %s.%s\n", cd[1].getColumnName(), fk.parentTable.tInfo, cd[0].getColumnName()));
                    }
                }
        }
        logger.info(sb.toString());

    }

    public void logTableData() {
        if (!logger.isInfoEnabled()) return;
        logTableData(this.tableMap);
    }


//    private String getTableKey(TableMetaData.TInfo tInfo) {
//        return String.format("%s.%s.%s", tInfo.catalog,tInfo.schema,tInfo.tableName);
//    }

    private String getColKey(TableMetaData.TInfo tInfo, String colname) {
        return String.format("%s.%s", tInfo.toSql(), colname);
    }


    protected ColumnMetaData toColData(TableMetaData.TInfo tInfo, ResultSet rsColumns, List<String> columnNames, Map<String, ColumnMetaData> columnaDataMap, List<String> pksKeys) throws SQLException {
        ColumnMetaData cd = null;
            String colName = rsColumns.getString(dbDriver.getMetaColumnName());
            String key = getColKey(tInfo, colName);
            cd = columnaDataMap.get(key);
            if (cd==null) {
//                LogUtils.printResultsetCurrentRow(Level.TRACE,logger,"Column",rsColumns,new String[]{"SQL"});
                cd = dbDriver.parseColumnResultset(rsColumns, columnNames, tInfo);
                cd.setPk(pksKeys==null ||  pksKeys.contains(key));
                columnaDataMap.put(key, cd);
            }

        return cd;
    }

    protected boolean skipTable(TableMetaData.TInfo tInfo) {
        boolean skipped = false;
        if (options.tablesToProcess==null) {
            skipped = options.excludeTableNamePattern != null &&
                    options.excludeTableNamePattern.matcher(tInfo.tableName).matches();
        } else {
            skipped = !options.tablesToProcess.contains(tInfo.tableName.toLowerCase());
        }
        if (skipped) logger.debug("Table {} skipped", tInfo.tableName);
        return skipped;
    }

    private ResultSet getColumn(TableMetaData.TInfo tInfo, String columnName) throws SQLException {
        return metadata.getColumns(tInfo.catalog, tInfo.schema, tInfo.tableName, columnName);
    }

    private Queue<TableMetaData.TInfo> searchTableNames() throws SQLException {
        Queue<TableMetaData.TInfo> out = new ArrayDeque<>();
        ResultSet rsTables = metadata.getTables(options.catalogPattern, options.schemaPattern, options.tableNamePattern, new String[]{"TABLE","table"});
        if (rsTables!=null) {
            while (rsTables.next()) {
                LogUtils.printResultsetCurrentRow(Level.TRACE, logger,"tables",rsTables, new String[]{"SQL"});
                try {
                    TableMetaData.TInfo tInfo = dbDriver.parseTablesResultset(rsTables);
                    if (!skipTable(tInfo)) {
                        out.add(tInfo);
                    }
                } catch (Exception e){
                    LogUtils.printResultsetCurrentRow(Level.ERROR, logger,"Error on dbdriver "+dbDriver, rsTables);
                    throw e;
                }

            }
            rsTables.close();
        }
        return out;
    }

    private List<String> getColumnNames(ResultSet rsColumns) throws SQLException {
        ResultSetMetaData md = rsColumns.getMetaData();
        int ccount = md.getColumnCount();
        List<String> columnNames = new ArrayList<>(ccount);
        for (int i=1;i<ccount;i++) {
            columnNames.add(md.getColumnName(i));
        }
        return columnNames;
    }

    private Stream<ColumnMetaData> fillColumns(TableMetaData.TInfo tInfo, Map<String, ColumnMetaData> columnaDataMap) throws SQLException {
        ResultSet rsPk = metadata.getPrimaryKeys(tInfo.catalog, tInfo.schema, tInfo.tableName);
        List<String> pksKeys = new ArrayList<>();
        while (rsPk.next()) {
            LogUtils.printResultsetCurrentRow(Level.TRACE,logger,"PKS for " + tInfo,rsPk,new String[]{"SQL"});
            String key = getColKey( tInfo, dbDriver.getPkRsPkColName(rsPk));
            pksKeys.add(key);
//            pksKeys.add(getColKey( getTableNameColumn))
        }
        rsPk.close();
        Stream.Builder<ColumnMetaData> b = Stream.builder();
        ResultSet rsColumns = getColumn(tInfo,null);
        List<String> columnNames = getColumnNames(rsColumns);
        while (rsColumns.next()) {
//            LogUtils.printResultsetCurrentRow(Level.TRACE,logger,"Column",rsColumns, new String[]{"SQL"});
            ColumnMetaData cd = toColData(tInfo, rsColumns, columnNames, columnaDataMap, pksKeys);
            b.add(cd);
        }

        rsColumns.close();
        return b.build();
    }

    private void fillUniqueConstraints(TableMetaData tableMetaData) throws SQLException{
        TableMetaData.TInfo tinfo = tableMetaData.tInfo;
        ResultSet rsIdx = metadata.getIndexInfo(tinfo.catalog, tinfo.schema, tinfo.tableName, true, true);
        Map<String, Set<String>> uqIndexes = new HashMap<>();
        while (rsIdx.next()) {
            LogUtils.printResultsetCurrentRow(Level.TRACE, logger,"getIndexInfo", rsIdx);
            UniqueConstraint.UniqueInfoRaw uqInfo = dbDriver.parseUqInfo(rsIdx);
            if (uqInfo.indexName!=null) {
                Set<String> s = uqIndexes.get(uqInfo.indexName);
                if (s==null) {
                    s = new HashSet<>();
                    uqIndexes.put(uqInfo.indexName,s);
                }
                s.add(uqInfo.columnName);
            }
        }
        rsIdx.close();

        for (Map.Entry<String, Set<String>> e : uqIndexes.entrySet()) {

            Set<ColumnMetaData> columnMetaDataSet = new HashSet<>();
            boolean isAllPk = true;
            for (String col: e.getValue()) {
                for (ColumnMetaData cd:tableMetaData.columns) {
                    if (cd.getColumnName().equals(col)) {
                        if (!cd.isPk()) isAllPk=false;
                        columnMetaDataSet.add(cd);
                    }
                }
            }
            UniqueConstraint uq = new UniqueConstraint(e.getKey(),columnMetaDataSet.toArray(new ColumnMetaData[columnMetaDataSet.size()]),isAllPk);
            tableMetaData.addUnique(uq);
        }
    }

    private Stream<FkMetaData> fillFk(TableMetaData.TInfo tInfo, Map<String, TableMetaData> tableDataMap, Map<String, ColumnMetaData> columnaDataMap) throws SQLException {
        ResultSet rsFk = metadata.getImportedKeys(tInfo.catalog,tInfo.schema,tInfo.tableName);
        Map<String, Set<FkMetaData.FkInfo>> fksMap = new HashMap<>();

        Stream.Builder<FkMetaData> b = Stream.builder();
//        if (true) return b.build();
        // Read all raw FK rows and close rsFk BEFORE recursing into other tables:
        // the recursion issues more metadata calls on the same connection, which
        // invalidates the open ResultSet (ORA-17027 on Oracle).
        List<FkMetaData.FkInfoRaw> rawFks = new ArrayList<>();
        while (rsFk.next()) {
            LogUtils.printResultsetCurrentRow(Level.TRACE, logger,"FKS for table "+tInfo.toString(), rsFk);
            try {
                rawFks.add(dbDriver.parseFkResultset(rsFk));
            } catch (Exception e) {
                LogUtils.printResultsetCurrentRow(Level.ERROR, logger,"Error on dbdriver "+dbDriver, rsFk);
                throw e;
            }
        }
        rsFk.close();

        for (FkMetaData.FkInfoRaw fkRawInfo : rawFks) {
            String fkname = fkRawInfo.fkname;
            String fkcolname = fkRawInfo.fkcolname;
            String pkcolname = fkRawInfo.pkcolname;
//            String pktablename = dbProxy.getFkRsPkTableName(rsFk);
//            String pkschemaname = dbProxy.getFkRsPkSchemaName(rsFk);
            TableMetaData.TInfo pkInfo = fkRawInfo.pkInfo;
            String keyFk = getColKey(tInfo,fkcolname);
            String keyPk = getColKey(pkInfo,pkcolname);
            ColumnMetaData coldatafk = columnaDataMap.get(keyFk);
            ColumnMetaData coldatapk = columnaDataMap.get(keyPk);
            Set<FkMetaData.FkInfo> l = fksMap.get(fkname);
            if (l==null) {
                l = new HashSet<>();
                fksMap.put(fkname,l);
            }
            TableMetaData td=tableDataMap.get(pkInfo.toSql());
            if (td==null) {
                td = TableMetaData.getMock(pkInfo.toSql());
            }
            if (coldatapk==null) {
                ResultSet rsTablesColumns = getColumn(pkInfo, pkcolname);
                List<String> columnNames = getColumnNames(rsTablesColumns);
                while (rsTablesColumns.next()) {
                    LogUtils.printResultsetCurrentRow(Level.TRACE, logger,"PKS-PK",rsTablesColumns, new String[]{"SQL"});
                    coldatapk = toColData(pkInfo, rsTablesColumns, columnNames, columnaDataMap, null);
                }
                /** Cascade foreign keys */
//                tableNames.remove(pktablename);
                td = createTableData(pkInfo, tableDataMap, columnaDataMap);
                rsTablesColumns.close();
            }
            if (coldatafk==null) {
                ResultSet rsTablesColumns = getColumn(tInfo, fkcolname);
                List<String> columnNames = getColumnNames(rsTablesColumns);
                while (rsTablesColumns.next()) {
                    LogUtils.printResultsetCurrentRow(Level.TRACE, logger,"PKS-FK",rsTablesColumns, new String[]{"SQL"});
                    coldatafk = toColData(tInfo, rsTablesColumns, columnNames, columnaDataMap, null);
                }
                rsTablesColumns.close();
            }
            coldatafk.setFk(true);
            l.add(new FkMetaData.FkInfo(td, coldatapk, coldatafk));

//            b.add(toFkData(currentTableName, rsFk,tableNames,tableDataMap));
        }

        for(Map.Entry<String, Set<FkMetaData.FkInfo>> e1  : fksMap.entrySet()) {
//            TableMetaData parentTable=null;
//            FkMetaData fk = new FkMetaData();
            TableMetaData parentTable=null;
            Set<ColumnMetaData[]> fkInfo = new HashSet<>();
            for (FkMetaData.FkInfo e2: e1.getValue()) {
                fkInfo.add(e2.columnMetaData);
//                pks[i] = e2.pkColumnMetaData;
//                fks[i] = e2.fkColumnMetaData;
                parentTable = e2.parentTable;
//                i++;
            }
            FkMetaData fk = new FkMetaData(parentTable,fkInfo);
            b.add(fk);
        }


        return b.build();
    }

    private TableMetaData createTableData(TableMetaData.TInfo tInfo, Map<String, TableMetaData> tableDataMap, Map<String, ColumnMetaData> columnaDataMap)   {
        try {
            String tKey = tInfo.toSql();
            TableMetaData td = tableDataMap.get(tKey);
            if (td!=null && !td.isMock()) return td;
//            String currentTableName = tables.poll();
            logger.info("Metadata for table {}",tInfo );
            ColumnMetaData[] columns = fillColumns(tInfo, columnaDataMap)
                    .toArray(ColumnMetaData[]::new);
            Set<FkMetaData> fks = fillFk(tInfo, tableDataMap, columnaDataMap).collect(Collectors.toSet());
            td = new TableMetaData(tInfo, columns, fks);
            fillUniqueConstraints(td);
            tableDataMap.put(tKey,td);
            return td;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private void logSchemas() throws SQLException {
        ResultSet rs = metadata.getSchemas();
        LogUtils.printResultset(Level.TRACE, logger,"Schemas",rs,null);
        rs.close();
        rs = metadata.getCatalogs();
        LogUtils.printResultset(Level.TRACE,logger,"Catalogs",rs,null);
        rs.close();

    }

    private void updateNullFkParents(){
        for (Map.Entry<String,TableMetaData> e: tableMap.entrySet()) {
            TableMetaData tm = e.getValue();
            for (FkMetaData m: tm.fks) {
                if (m.parentTable.isMock()) {
                    m.parentTable = tableMap.get(m.parentTable.getMock());
                    if (m.parentTable==tm) {
                        tm.setSelfParent(true);
                        tm.setSelfFK(m);
                    }
                }
            }
        }
    }


    private void initMetadata() throws SQLException {
//        ResultSet rs = getColumn("DM_FIELD", "ID");
//        Utils.printResultset("getColumn", rs);
//        if (true) return null;

        logSchemas();
        Queue<TableMetaData.TInfo> tableNames = searchTableNames();
        Map<String, ColumnMetaData> columnaDataMap = new HashMap<>();

        while (!tableNames.isEmpty()) {
            TableMetaData.TInfo tInfo = tableNames.poll();
            createTableData(tInfo, tableMap, columnaDataMap);
        }
        // TODO: update fk null parents
        updateNullFkParents();
//        return tableNames.stream().map(t -> createTableData(t)).toArray(TableData[]::new);
        logger.info("Found metadata for {} tables", tableMap.size());
    }

    public Map<String, TableMetaData> getTableMap() {
        return tableMap;
    }

    public void addLogicFk(String fkTablename, String fkColumnName, String pkTableName, String pkColumnName) {
        TableMetaData tableMetaDataFk = tableMap.values().stream().filter(t ->
                        t.tInfo.tableName.equalsIgnoreCase(fkTablename))
                .findFirst().orElse(null);
        TableMetaData tableMetaDataPk = tableMap.values().stream().filter(t ->
                        t.tInfo.tableName.equalsIgnoreCase(pkTableName))
                .findFirst().orElse(null);
        ColumnMetaData fkCol = null;
        ColumnMetaData pkCol = null;
        if (tableMetaDataFk!=null && tableMetaDataPk!=null) {
            for (ColumnMetaData cmd : tableMetaDataFk.columns) {
                if (cmd.getColumnName().equalsIgnoreCase(fkColumnName)) {
                    fkCol = cmd;
                    break;
                }
            }
            for (ColumnMetaData cmd : tableMetaDataPk.columns) {
                if (cmd.getColumnName().equalsIgnoreCase(pkColumnName)) {
                    pkCol = cmd;
                    break;
                }
            }
        }
        if (fkCol!=null && pkCol!=null) {
            FkMetaData fkMeta = new FkMetaData(tableMetaDataPk, Collections.singleton(new ColumnMetaData[]{pkCol,fkCol}));
            tableMetaDataFk.addLogicFk(fkMeta);
        }
    }


}

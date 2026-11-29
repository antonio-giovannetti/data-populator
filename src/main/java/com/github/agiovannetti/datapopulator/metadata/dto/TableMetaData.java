package com.github.agiovannetti.datapopulator.metadata.dto;

import java.io.Serializable;
import java.util.*;

public class TableMetaData implements Serializable {

    private TableMetaData(String mock) {
        this(null,null,null);
        this.mock= mock;
    }

    public static TableMetaData getMock(String key) {
        if (_MOCKS.containsKey(key)) return _MOCKS.get(key);
        TableMetaData out = new TableMetaData(key);
        _MOCKS.put(key,out);
        return out;
    }
    private static Map<String, TableMetaData> _MOCKS = new HashMap<>();
    private int rowsWritten;
    public static class TInfo implements Serializable{
        public final String schema;
        public final String catalog;
        public final String tableName;

        public TInfo(String catalog,String schema, String tableName) {
            this.schema = schema;
            this.catalog = catalog;
            this.tableName = tableName;
        }

        public String toSqlQuoted() {
            if (catalog==null) return String.format("\"%s\".\"%s\"", schema,tableName);
            if (schema==null) return String.format("\"%s\".\"%s\"", catalog,tableName);
            return String.format("\"%s\".\"%s\".\"%s\"", catalog, schema,tableName);
        }

        public String toSql() {
            if (catalog==null) return String.format("%s.%s", schema,tableName);
            if (schema==null) return String.format("%s.%s", catalog,tableName);
            return String.format("%s.%s.%s", catalog, schema,tableName);
        }
        @Override
        public String toString() {
            return toSql();
        }
    }

    public final TInfo tInfo;
    private boolean processed = false;
    /**
     * indexed by column name
     */
//    public Map<String, ColumnMetaData> columns;
    public final ColumnMetaData[] columns;
    public ColumnMetaData[] pks;
    public Set<FkMetaData> fks;
    private String mock;
    public Set<UniqueConstraint> uniqueConstraints;

    private boolean selfParent = false;

    private FkMetaData selfFK = null;


    public boolean isProcessed() {
        return processed;
    }

    public boolean isSelfParent() {
        return selfParent;
    }

    public void setSelfParent(boolean selfParent) {
        this.selfParent = selfParent;
    }

    public void setSelfFK(FkMetaData selfFK) {
        this.selfFK = selfFK;
    }

    public boolean isMock() {
        return mock!=null;
    }

    public String getMock() {
        return mock;
    }

    public FkMetaData getSelfFK() {
        return selfFK;
    }

    public void setProcessed() {
        this.processed = true;
    }

    public TableMetaData(TInfo tInfo,ColumnMetaData[] columns,/* Map<String, ColumnMetaData> columns,*/ Set<FkMetaData> fks) {
        this.tInfo = tInfo;
        this.columns = columns;
        this.fks = fks;
        if (fks!=null) {
            for (FkMetaData fk: fks) {
                if (fk.parentTable==this) {
                    fk.parentTable=this;
                    selfParent = true;
                    selfFK = fk;
                }
            }
        }
        if (columns!=null) this.pks = Arrays.stream(columns).filter(ColumnMetaData::isPk).toArray(ColumnMetaData[]::new);
//        this.deps = deps;
    }

    public void addLogicFk(FkMetaData logicFk) {
        if (logicFk==null || logicFk.parentTable==null)  return;
        if (fks==null) fks = new HashSet<>();
        fks.add(logicFk);
    }

    @Override
    public String toString() {
        return tInfo.toString();
    }

    public void addUnique(UniqueConstraint uq) {
        if (uniqueConstraints==null) uniqueConstraints = new HashSet<>();
        uniqueConstraints.add(uq);
    }

    public void writtenRow() {
        rowsWritten++;
    }

    public int getRowsWritten() {
        return rowsWritten;
    }
}

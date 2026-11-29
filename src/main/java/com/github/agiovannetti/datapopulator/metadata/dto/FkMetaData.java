package com.github.agiovannetti.datapopulator.metadata.dto;

import java.io.Serializable;
import java.util.Set;

public class FkMetaData implements Serializable {

    public static class FkInfoRaw implements Serializable{
        public final String fkname;
        public final String fkcolname;
        public final String pkcolname;
        public final TableMetaData.TInfo pkInfo;

        public FkInfoRaw(String fkname, String fkcolname, String pkcolname, TableMetaData.TInfo pkInfo) {
            this.fkname = fkname;
            this.fkcolname = fkcolname;
            this.pkcolname = pkcolname;
            this.pkInfo = pkInfo;
        }
    }

    public static class FkInfo implements Serializable{
        public ColumnMetaData[] columnMetaData = new ColumnMetaData[2];
        public TableMetaData parentTable;

        public FkInfo(TableMetaData parentTable, ColumnMetaData pkColumnMetaData, ColumnMetaData fkColumnMetaData) {
            this.columnMetaData[0] = pkColumnMetaData;
            this.columnMetaData[1] = fkColumnMetaData;
            this.parentTable = parentTable;
        }
    }

    public TableMetaData parentTable;
    public Set<ColumnMetaData[]> columnMetaData; // [0]=pk, [1]=fk
//    public ColumnMetaData[] fkColumnMetaData;

//    public FkMetaData() {
//    }

    public FkMetaData(TableMetaData parentTable, Set<ColumnMetaData[]> columnMetaData) {
//        this.fkColumnMetaData = fkColumnMetaData;
        this.parentTable = parentTable;
        this.columnMetaData = columnMetaData;
//        this.pkColumnMetaData = pkColumnMetaData;
    }

    public FkMetaData setParentTable(TableMetaData parentTable) {
        this.parentTable = parentTable;
        return this;
    }

    public void addFkItem(ColumnMetaData[] fkItem) {
        columnMetaData.add(fkItem);
    }


    @Override
    public String toString() {
        ColumnMetaData[] c = columnMetaData.iterator().next();
        return String.format("%s->%s",c[1].toStringSQL(),c[0].toStringSQL());
    }
}

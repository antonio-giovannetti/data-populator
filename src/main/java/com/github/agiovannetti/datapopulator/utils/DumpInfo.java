package com.github.agiovannetti.datapopulator.utils;

public class DumpInfo {
    Object[] pks;
    String tableName;

    private DumpInfo(Object[] pks, String tableName) {
        this.pks = pks;
        this.tableName = tableName;
    }

    public static DumpInfo build(Object[] pks, String tableName) {
        return new DumpInfo(pks,tableName);
    }
}

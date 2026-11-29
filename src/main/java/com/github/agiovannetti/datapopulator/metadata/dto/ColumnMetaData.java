package com.github.agiovannetti.datapopulator.metadata.dto;

import java.io.Serializable;
import java.util.Iterator;
import java.util.Map;

public class ColumnMetaData implements Serializable {
    private Map<String, Object> metadataValues;
    private String columnName;
    private int sqlType;
    private int maxLen;
    private boolean pk;
    private boolean fk=false;
    private boolean autoIncrement;
    private boolean nullable;
    private Object defaultValue;
    private TableMetaData.TInfo tInfo;


    public <T> T getMetadataValue(String key, Class<T> clazz) {
        if (metadataValues==null) return null;
        return (T) metadataValues.get(key);
    }

    public ColumnMetaData(TableMetaData.TInfo tInfo, Map<String, Object> metadataValues) {
        this.tInfo = tInfo;
        this.metadataValues = metadataValues;
    }
    
    public ColumnMetaData(String columnName, int sqlType, int maxLen, boolean nullable, boolean autoIncrement, Object defaultValue, boolean pk) {
        this.columnName = columnName;
        this.sqlType = sqlType;
        this.nullable = nullable;
        this.autoIncrement = autoIncrement;
        this.defaultValue = defaultValue;
        this.pk = pk;
        this.maxLen = maxLen;
    }

    public ColumnMetaData setFk(boolean fk) {
        this.fk = fk;
        return this;
    }

    public ColumnMetaData setPk(boolean pk) {
        this.pk = pk;
        return this;
    }

    public TableMetaData.TInfo getTInfo() {
        return tInfo;
    }

    public int getMaxLen() {
        return maxLen;
    }

    public String getColumnName() {
        return columnName;
    }

    public int getSqlType() {
        return sqlType;
    }

    public boolean isPk() {
        return pk;
    }

    public boolean isFk() {
        return fk;
    }

    public boolean isAutoIncrement() {
        return autoIncrement;
    }

    public boolean isNullable() {
        return nullable;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }


    public ColumnMetaData setColumnName(String columnName) {
        this.columnName = columnName;
        return this;
    }

    public ColumnMetaData setSqlType(int sqlType) {
        this.sqlType = sqlType;
        return this;
    }

    public ColumnMetaData setMaxLen(int maxLen) {
        this.maxLen = maxLen;
        return this;
    }

    public ColumnMetaData setAutoIncrement(boolean autoIncrement) {
        this.autoIncrement = autoIncrement;
        return this;
    }

    public ColumnMetaData setNullable(boolean nullable) {
        this.nullable = nullable;
        return this;
    }

    public ColumnMetaData setDefaultValue(Object defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    public String printMap() {
        StringBuilder sb = new StringBuilder();
        Iterator it = metadataValues.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry pair = (Map.Entry)it.next();
            sb.append(pair.getKey()).append(" = ").append(pair.getValue()).append('\n');
        }
        return sb.toString();
    }

    public String toStringSQL() {
        return String.format("%s.%s", tInfo, columnName);
    }

    public String toString(boolean full) {
        final StringBuilder sb = new StringBuilder("ColumnMetaData{");
        sb.append("columnName='").append(columnName).append('\'');
        sb.append(", table=").append(tInfo);
        sb.append(", type=").append(sqlType);
        if (full) {
            sb.append(", maxLen=").append(maxLen);
            sb.append(", pk=").append(pk);
            sb.append(", autoIncrement=").append(autoIncrement);
            sb.append(", nullable=").append(nullable);
            sb.append(", defaultValue=").append(defaultValue);
            sb.append(", metadataValues=").append(printMap());
        }
        sb.append('}');
        return sb.toString();

    }


    @Override
    public String toString() {
        return toString(false);
    }
}

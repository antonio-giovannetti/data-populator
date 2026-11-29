package com.github.agiovannetti.datapopulator.metadata.parser.mariadb;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.UniqueConstraint;
import com.github.agiovannetti.datapopulator.DbOptions;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import org.apache.commons.lang3.ObjectUtils;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

public class MariadbDriver extends AbstractDbDriver {

    private static Map<String, Integer> DATATYPE = new HashMap<>();
    static {
        DATATYPE.put("varchar", Types.VARCHAR);
        DATATYPE.put("longtext", Types.LONGNVARCHAR);
        DATATYPE.put("bigint", Types.BIGINT);
        DATATYPE.put("date", Types.DATE);
        DATATYPE.put("time", Types.TIME);
        DATATYPE.put("timestamp", Types.TIMESTAMP);
        DATATYPE.put("datetime", Types.DATE);
        DATATYPE.put("int", Types.INTEGER);
        DATATYPE.put("tinyint", Types.INTEGER);
        DATATYPE.put("decimal", Types.DECIMAL);
        DATATYPE.put("blob", Types.BLOB);
        DATATYPE.put("double", Types.DOUBLE);
        DATATYPE.put("smallint", Types.INTEGER);
        DATATYPE.put("enum", null);
        DATATYPE.put("float", Types.FLOAT);
        DATATYPE.put("bit", Types.BOOLEAN);
        DATATYPE.put("char", Types.CHAR);

    }


    @Override
    public void init(DbOptions options) throws SQLException {
        super.init(options);
        metadataAdapter = new Mariadb10_6MetadataAdapter(options.connection);
    }

    @Override
    public TableMetaData.TInfo parseTablesResultset(ResultSet rsTables) throws SQLException {
        return new TableMetaData.TInfo(rsTables.getString("TABLE_CATALOG"),
                rsTables.getString("TABLE_SCHEMA"),
                rsTables.getString("TABLE_NAME"));
    }

    @Override
    public FkMetaData.FkInfoRaw parseFkResultset(ResultSet fkResultset) throws SQLException {
        TableMetaData.TInfo tInfo = new TableMetaData.TInfo(fkResultset.getString("TABLE_CATALOG"),
                fkResultset.getString("REFERENCED_TABLE_SCHEMA"),
                fkResultset.getString("REFERENCED_TABLE_NAME"));
        return new FkMetaData.FkInfoRaw(fkResultset.getString("CONSTRAINT_NAME"),
                fkResultset.getString("COLUMN_NAME"),
                fkResultset.getString("REFERENCED_COLUMN_NAME"),tInfo);
    }


    protected void updateColumnMetadata(ResultSet rsColumns, ColumnMetaData columnMetaData) throws SQLException {
        String sDt = rsColumns.getString("DATA_TYPE");
        String sMaxLen = rsColumns.getString("CHARACTER_MAXIMUM_LENGTH");
        Long maxLen = sMaxLen!=null ? Long.parseLong(sMaxLen) : 0L;
        Integer dt = ObjectUtils.defaultIfNull(DATATYPE.get(sDt), 0);
        boolean autoinc = false; // TODO: not implemented
        columnMetaData.setColumnName(rsColumns.getString("COLUMN_NAME"));
        columnMetaData.setSqlType(dt);
        columnMetaData.setMaxLen(maxLen.intValue());
        columnMetaData.setNullable(rsColumns.getBoolean("IS_NULLABLE"));
        columnMetaData.setAutoIncrement(autoinc);
        columnMetaData.setDefaultValue(rsColumns.getObject("COLUMN_DEFAULT"));
        columnMetaData.setPk(false);
    }

    @Override
    public boolean matches(DatabaseMetaData metaData) throws SQLException {
        return "MariaDB".equals(metaData.getDatabaseProductName());
    }

    @Override
    protected String getMetaColumnName() throws SQLException {
        return "COLUMN_NAME";
    }

//    @Override
//    public Class toJavaType(ColumnMetaData columnMetaData) {
//
//        return super.toJavaType(columnMetaData);
//    }


    @Override
    public String generateColumnSqlFragment(ColumnMetaData columnMetaData) {
        return columnMetaData.getColumnName();
    }

    @Override
    public String generateTableSqlFragment(TableMetaData.TInfo tinfo)  {
        return  String.format("%s.%s", tinfo.schema, tinfo.tableName);
//        return  tinfo.toSql();
    }

    @Override
    public String getPkRsPkColName(ResultSet pkResultset) throws SQLException {
        return pkResultset.getString("COLUMN_NAME");
    }

    @Override
    protected UniqueConstraint.UniqueInfoRaw parseUqInfo(ResultSet idxResultSet) throws SQLException {
        return new UniqueConstraint.UniqueInfoRaw(idxResultSet.getString("CONSTRAINT_NAME"),
                idxResultSet.getString("COLUMN_NAME"));
    }

}

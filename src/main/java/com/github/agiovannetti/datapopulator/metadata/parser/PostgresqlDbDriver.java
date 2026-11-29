package com.github.agiovannetti.datapopulator.metadata.parser;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.UniqueConstraint;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PostgresqlDbDriver extends AbstractDbDriver {

    public TableMetaData.TInfo parseTablesResultset(ResultSet rsTables) throws SQLException {
        return new TableMetaData.TInfo(rsTables.getString("TABLE_CAT"),
                rsTables.getString("TABLE_SCHEM"),
                rsTables.getString("TABLE_NAME"));
    }

    @Override
    public FkMetaData.FkInfoRaw parseFkResultset(ResultSet rsFk) throws SQLException {
        TableMetaData.TInfo tInfo = new TableMetaData.TInfo(rsFk.getString("pktable_schem"),
                rsFk.getString("pktable_cat"),
                rsFk.getString("pktable_name"));
        return new FkMetaData.FkInfoRaw(rsFk.getString("fk_name"),
                rsFk.getString("fkcolumn_name"),rsFk.getString("pkcolumn_name"),tInfo);
    }

    @Override
    protected void updateColumnMetadata(ResultSet rsColumns, ColumnMetaData columnMetaData) throws SQLException {
        columnMetaData.setColumnName(rsColumns.getString("COLUMN_NAME"));
        columnMetaData.setSqlType(rsColumns.getInt("DATA_TYPE"));
        columnMetaData.setMaxLen(rsColumns. getInt("COLUMN_SIZE"));
        columnMetaData.setNullable(rsColumns.getBoolean("IS_NULLABLE"));
        columnMetaData.setAutoIncrement(rsColumns.getBoolean("IS_AUTOINCREMENT"));
        columnMetaData.setDefaultValue(rsColumns.getObject("COLUMN_DEF"));
        columnMetaData.setPk(false);
    }

    @Override
    public String getPkRsPkColName(ResultSet fkResultset) throws SQLException {
        return fkResultset.getString("column_name");
    }

    @Override
    protected UniqueConstraint.UniqueInfoRaw parseUqInfo(ResultSet idxResultSet) throws SQLException {
        return new UniqueConstraint.UniqueInfoRaw(idxResultSet.getString("INDEX_NAME"),
                idxResultSet.getString("COLUMN_NAME"));
    }

    @Override
    public boolean matches(DatabaseMetaData metaData) throws SQLException {
        return "PostgreSQL".equals(metaData.getDatabaseProductName());
    }

    @Override
    public String generateColumnSqlFragment(ColumnMetaData columnMetaData) {
        return String.format("\"%s\"",columnMetaData.getColumnName());
    }

    @Override
    public String generateTableSqlFragment(TableMetaData.TInfo tinfo) {
        return tinfo.toSqlQuoted();
    }
}

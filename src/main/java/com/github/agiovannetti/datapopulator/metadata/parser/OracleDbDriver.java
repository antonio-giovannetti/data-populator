package com.github.agiovannetti.datapopulator.metadata.parser;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.UniqueConstraint;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OracleDbDriver extends AbstractDbDriver {

    @Override
    public TableMetaData.TInfo parseTablesResultset(ResultSet rsTables) throws SQLException {
        return new TableMetaData.TInfo(rsTables.getString("TABLE_CAT"),
                rsTables.getString("TABLE_SCHEM"),
                rsTables.getString("TABLE_NAME"));
    }

    @Override
    public FkMetaData.FkInfoRaw parseFkResultset(ResultSet fkResultset) throws SQLException {
        TableMetaData.TInfo tInfo = new TableMetaData.TInfo(fkResultset.getString("PKTABLE_CAT"),
                fkResultset.getString("PKTABLE_SCHEM"),
                fkResultset.getString("PKTABLE_NAME"));
        return new FkMetaData.FkInfoRaw(fkResultset.getString("FK_NAME"),
                fkResultset.getString("FKCOLUMN_NAME"),
                fkResultset.getString("PKCOLUMN_NAME"),tInfo);
    }

    @Override
    protected void updateColumnMetadata(ResultSet rsColumns, ColumnMetaData columnMetaData) throws SQLException {
        columnMetaData.setColumnName(rsColumns.getString("COLUMN_NAME"));
        columnMetaData.setSqlType(rsColumns.getInt("DATA_TYPE"));
        columnMetaData.setMaxLen(rsColumns.getInt("COLUMN_SIZE"));
        columnMetaData.setNullable(rsColumns.getBoolean("NULLABLE"));
        columnMetaData.setAutoIncrement(rsColumns.getBoolean("IS_AUTOINCREMENT"));
        // COLUMN_DEF is an Oracle LONG: it can be read only once per row, and it was
        // already read by AbstractDbDriver.parseColumnResultset, so reuse that value.
        columnMetaData.setDefaultValue(columnMetaData.getMetadataValue("COLUMN_DEF", Object.class));
        columnMetaData.setPk(false);
    }

    @Override
    public boolean matches(DatabaseMetaData metaData) throws SQLException {
        return metaData.getDatabaseProductName().startsWith("Oracle");
    }

    @Override
    protected String getMetaColumnName() throws SQLException {
        return "COLUMN_NAME";
    }

    @Override
    public String generateColumnSqlFragment(ColumnMetaData columnMetaData) {
        return columnMetaData.getColumnName();
    }

    @Override
    public String generateTableSqlFragment(TableMetaData.TInfo tinfo)  {
        return tinfo.toSql();
    }

    @Override
    public String getPkRsPkColName(ResultSet pkResultset) throws SQLException {
        return pkResultset.getString("COLUMN_NAME");
    }

    @Override
    protected UniqueConstraint.UniqueInfoRaw parseUqInfo(ResultSet idxResultSet) throws SQLException {
        return new UniqueConstraint.UniqueInfoRaw(idxResultSet.getString("INDEX_NAME"),
                idxResultSet.getString("COLUMN_NAME"));
    }

    @Override
    public void insertLimitOffsetClause(StringBuilder sql, Integer limit, Integer offset) {
        if (offset!=null) {
            sql.append(" OFFSET ").append(offset).append(" ROWS ");
        }
        if (limit!=null) {
            sql.append(" FETCH NEXT ").append(limit).append(" ROWS ONLY");
        }
    }
}

package com.github.agiovannetti.datapopulator.metadata.parser;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.UniqueConstraint;
import com.github.agiovannetti.datapopulator.DbOptions;
import com.github.agiovannetti.datapopulator.dml.DefaultTypeMapper;
import com.github.agiovannetti.datapopulator.dml.TypeMapper;

import java.math.BigDecimal;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public abstract class AbstractDbDriver {
    private static final String TABLE_NAME_COLUMN = "TABLE_NAME";
    protected TypeMapper TYPEMAPPER = new DefaultTypeMapper();

    protected DbOptions options;
    protected MetadataAdapter metadataAdapter;
    protected AbstractDbDriver(){}

    public MetadataAdapter getMetadataAdapter() {
        return metadataAdapter;
    }

    public abstract boolean matches(DatabaseMetaData metaData) throws SQLException;

    public Class toJavaType(ColumnMetaData columnMetaData){
        if (Types.NUMERIC==columnMetaData.getSqlType()) {
            // To store boolean in Oracle we use NUMERIC(1)
            // Drivers store COLUMN_SIZE as Integer (H2, Postgres) or BigDecimal (Oracle): read as Number.
            Number colSize = columnMetaData.getMetadataValue("COLUMN_SIZE", Number.class);
            if (colSize == null) {
                return TYPEMAPPER.typeToClass(columnMetaData);
            }
            if (colSize.intValue()==1) {
                return Boolean.class;
            }
            if (colSize.intValue()<6) { // smallint
                return Byte.class;
            }
        }
        if (Types.VARBINARY==columnMetaData.getSqlType()) {
            return UUID.class;
        }
        return TYPEMAPPER.typeToClass(columnMetaData);
    }


    public void init(DbOptions options) throws SQLException {
        this.options = options;
        metadataAdapter = new MetadataAdapter(options.connection);
        System.out.printf("Db driver class %s\n",getClass().getName() );
    }

    protected String getMetaColumnName() throws SQLException{
        return "COLUMN_NAME";
    }

    /**
     * To append to <code>SELECT</code> clause or <code>INSERT INTO ... (</code> clause to select column
     * @param columnMetaData
     * @return
     * @throws SQLException
     */
    public abstract String generateColumnSqlFragment(ColumnMetaData columnMetaData);

    /**
     * To append to <code>FROM</code> clause or <code>INSERT INTO</code> clause
     * @param tinfo
     * @return
     * @throws SQLException
     */
    public abstract String generateTableSqlFragment(TableMetaData.TInfo tinfo);

    protected abstract String getPkRsPkColName(ResultSet fkResultset) throws SQLException;

    /**
     * To parse {@link DatabaseMetaData#getIndexInfo(String, String, String, boolean, boolean)} 
     * @param idxResultSet
     * @return
     * @throws SQLException
     */
    protected abstract UniqueConstraint.UniqueInfoRaw parseUqInfo(ResultSet idxResultSet) throws SQLException;

    /**
     * To parse {@link DatabaseMetaData#getTables(String, String, String, String[])}
     * @param rsTables
     * @return
     * @throws SQLException
     */
    protected abstract TableMetaData.TInfo parseTablesResultset(ResultSet rsTables) throws SQLException;

    /**
     * To parse {@link DatabaseMetaData#getImportedKeys(String, String, String)}
     * @param rsFk
     * @return
     * @throws SQLException
     */
    protected abstract FkMetaData.FkInfoRaw parseFkResultset(ResultSet rsFk) throws SQLException;


    protected abstract void updateColumnMetadata(ResultSet rsColumns, ColumnMetaData columnMetaData) throws SQLException;

    /**
     * To parse {@link DatabaseMetaData#getColumns(String, String, String, String)}
     * @param rsColumns
     * @return
     * @throws SQLException
     */
    public ColumnMetaData parseColumnResultset(ResultSet rsColumns, List<String> columnNames, TableMetaData.TInfo tInfo) throws SQLException {
            Map<String, Object> columns = new HashMap<String, Object>();
            for (String columnName: columnNames) {
                columns.put(columnName, rsColumns.getObject(columnName));
            }
            ColumnMetaData out = new ColumnMetaData(tInfo, columns);
            updateColumnMetadata(rsColumns, out);
            return out;
    }


    public void insertLimitOffsetClause(StringBuilder sql, Integer limit, Integer offset) {
        if (limit!=null) {
            sql.append(" LIMIT ").append(limit);
        }
        if (offset!=null) {
            sql.append(" OFFSET ").append(offset);
        }
    }
}

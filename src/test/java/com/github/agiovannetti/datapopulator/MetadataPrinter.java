package com.github.agiovannetti.datapopulator;

import com.github.agiovannetti.datapopulator.misc.LogUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MetadataPrinter {
    public enum TableTypes {
        TABLE, SEQUENCE,INDEX;
    }

    public enum DBimpl {
        PG("table_schem","TABLE_CAT","TABLE_NAME"),
        H2("table_schem","TABLE_CAT","TABLE_NAME");
        String tableSchemaColumn;
        String tableCatalogColumn;
        String tableNameColumn;

        DBimpl(String tableSchemaColumn, String tableCatalogColumn, String tableNameColumn) {
            this.tableSchemaColumn = tableSchemaColumn;
            this.tableCatalogColumn = tableCatalogColumn;
            this.tableNameColumn = tableNameColumn;
        }
    }

    private DatabaseMetaData databaseMetaData;
    private DBimpl dBimpl;

    public MetadataPrinter(DatabaseMetaData databaseMetaData, DBimpl dBimpl) {
        this.databaseMetaData = databaseMetaData;
        this.dBimpl = dBimpl;
    }

    public static final Logger logger = LoggerFactory.getLogger(MetadataPrinter.class);

    private void printSchema(String catalog, String schema ) throws SQLException {
        System.out.printf("Catalog %s, schema %s\n",catalog,schema);
        ResultSet rst = databaseMetaData.getTables(catalog,schema, null,new String[]{TableTypes.TABLE.name()});
        while (rst.next()) {
            LogUtils.printResultsetCurrentRow(Level.TRACE, logger, "Tables",rst,new String[]{"SQL"});
            String tableName = rst.getString(dBimpl.tableNameColumn);
            ResultSet rsi = databaseMetaData.getIndexInfo(catalog, schema, tableName, true, false);
            LogUtils.printResultset(Level.TRACE,logger, "IndexInfo for table " + tableName,rsi,new String[]{"SQL"});
            rsi.close();
        }
        rst.close();
        //        databaseMetaData.getTables()
    }

    public void print() throws SQLException {
        System.out.printf("DB %s %s",databaseMetaData.getDatabaseProductName(),databaseMetaData.getDatabaseProductVersion());
        ResultSet rs2 = databaseMetaData.getCatalogs();
        ResultSet rs1 = databaseMetaData.getSchemas();
        while (rs2.next()) {
            String cat = rs2.getString(dBimpl.tableCatalogColumn);
            while (rs1.next()) {
                String schema = rs1.getString(dBimpl.tableSchemaColumn);
                if (!"public".equalsIgnoreCase(schema)) continue;
                printSchema(cat,schema);
            }
        }
        rs2.close();
        rs1.close();

    }
}

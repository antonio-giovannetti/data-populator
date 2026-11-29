package com.github.agiovannetti.datapopulator.metadata.parser;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.UniqueConstraint;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

public class H2DbDriver2 extends H2DbDriver {

    @Override
    public TableMetaData.TInfo parseTablesResultset(ResultSet rsTables) throws SQLException {
        return new TableMetaData.TInfo(rsTables.getString("TABLE_CAT"),
                rsTables.getString("TABLE_SCHEM"),
                rsTables.getString("TABLE_NAME"));
    }

    public boolean matches(DatabaseMetaData metaData) throws SQLException {
        return "H2".equals(metaData.getDatabaseProductName()) & metaData.getDriverMajorVersion()==2;
    }

    public FkMetaData.FkInfoRaw parseFkResultset(ResultSet fkResultset) throws SQLException {
        TableMetaData.TInfo tInfo = new TableMetaData.TInfo(fkResultset.getString("PKTABLE_CAT"),
                fkResultset.getString("PKTABLE_SCHEM"),
                fkResultset.getString("PKTABLE_NAME"));
        return new FkMetaData.FkInfoRaw(fkResultset.getString("FK_NAME"),
                fkResultset.getString("FKCOLUMN_NAME"),
                fkResultset.getString("PKCOLUMN_NAME"),tInfo);
    }


}

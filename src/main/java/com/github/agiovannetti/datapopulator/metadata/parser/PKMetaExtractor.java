package com.github.agiovannetti.datapopulator.metadata.parser;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface PKMetaExtractor {

    String getPkRsPkColName(ResultSet fkResultset) throws SQLException;
    String getPkRsPkTableName(ResultSet fkResultset) throws SQLException;
}

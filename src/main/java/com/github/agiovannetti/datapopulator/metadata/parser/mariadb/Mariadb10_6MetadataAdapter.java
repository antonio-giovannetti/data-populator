package com.github.agiovannetti.datapopulator.metadata.parser.mariadb;

import com.github.agiovannetti.datapopulator.metadata.parser.MetadataAdapter;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Mariadb10_6MetadataAdapter extends MetadataAdapter {

    public Mariadb10_6MetadataAdapter(Connection connection) throws SQLException {
        super(connection);
    }

    private ResultSet executeQuery(StringBuilder sb, List<String> params, List<? extends Object> conditions, boolean print) throws SQLException {
        if (conditions!=null && conditions.size()!=0) {
            sb.append(" WHERE ").append(StringUtils.join(conditions, " AND "));
        }
        if (print) {
            System.out.printf("\nQUERY:%s\n%s\n",sb, StringUtils.join(params,"--"));
        }

        PreparedStatement stmt = connection.prepareStatement(sb.toString());
        int i = 1;
        for (Object p:params) {
            if (print) {
                System.out.printf("\nQUERY PARAM:%s\n%s\n",i, String.valueOf(p));
            }
            stmt.setString(i++,String.valueOf(p));
        }
        ResultSet out = stmt.executeQuery();
        return out;

    }

    private boolean generateConditions(String[][] colVals,List<String> conditions,List<String> params) {
        boolean empty = true;
        for (String[] colVal: colVals) {
            if (StringUtils.isNotEmpty(colVal[1])) {
                empty = false;
                String op = "like";
                if (colVal.length>2) {
                    op = ObjectUtils.defaultIfNull(colVal[2],"like");
                }
                conditions.add(String.format("%s %s ?", colVal[0], op));
                if ("like".equals(op)) {
                    params.add(String.format("%%%s%%",colVal[1]));
                } else {
                    params.add(String.format("%s",colVal[1]));
                }
            }
        }
        return empty;
//        if (StringUtils.isNotEmpty(catalog)) {
//            conditions.add("TABLE_CATALOG like ?");
//            params.add(String.format("%%%s%%",catalog));
//        }
//        if (StringUtils.isNotEmpty(schemaPattern)) {
//            conditions.add("TABLE_SCHEMA like ?");
//            params.add(String.format("%%%s%%",schemaPattern));
//        }
//        if (StringUtils.isNotEmpty(tableNamePattern)) {
//            conditions.add("TABLE_NAME like ?");
//            params.add(String.format("%%%s%%",tableNamePattern));
//        }
    }

    @Override
    public ResultSet getImportedKeys(String catalog, String schemaPattern, String tableNamePattern) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT cu.* from information_schema.KEY_COLUMN_USAGE cu");
        sb.append(" join information_schema.TABLE_CONSTRAINTS tc\n")
                .append(" on tc.CONSTRAINT_CATALOG=cu.CONSTRAINT_CATALOG\n")
                .append(" and tc.CONSTRAINT_SCHEMA=cu.CONSTRAINT_SCHEMA\n")
                .append(" and tc.CONSTRAINT_NAME=cu.CONSTRAINT_NAME\n")
                .append(" and tc.TABLE_NAME=cu.TABLE_NAME");
//        sb.append(" where tc.CONSTRAINT_TYPE='FOREIGN KEY'");
        List<String> conditions = new ArrayList<>();
        List<String> params = new ArrayList<>();
        String[][] whereCond = new String[][]{new String[]
                {"tc.CONSTRAINT_TYPE", "FOREIGN KEY","="},
                {"cu.CONSTRAINT_CATALOG", catalog}, new String[]{"cu.CONSTRAINT_SCHEMA", schemaPattern}, new String[]{"cu.TABLE_NAME", tableNamePattern}};
        boolean empty = generateConditions(whereCond, conditions, params);
        return executeQuery(sb,params,conditions, false);
//        return super.getImportedKeys(catalog, schema, table);
    }

    @Override
    public ResultSet getColumns(String catalog, String schemaPattern, String tableNamePattern, String columnNamePattern) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT * FROM information_schema.columns");
        List<String> conditions = new ArrayList<>();
        List<String> params = new ArrayList<>();
        String[][] whereCond = new String[][]{new String[]
                {"COLUMN_NAME", columnNamePattern},
                {"TABLE_CATALOG", catalog}, new String[]{"TABLE_SCHEMA", schemaPattern}, new String[]{"TABLE_NAME", tableNamePattern}};
        boolean empty = generateConditions(whereCond,conditions,params);
        return executeQuery(sb,params,conditions, false);
//        return super.getColumns(catalog, schemaPattern, tableNamePattern, columnNamePattern);
    }

    @Override
    public ResultSet getIndexInfo(String catalog, String schemaPattern, String tableNamePattern, boolean unique, boolean approximate) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT cu.* from information_schema.KEY_COLUMN_USAGE cu");
        sb.append(" join information_schema.TABLE_CONSTRAINTS tc\n")
                .append(" on tc.CONSTRAINT_CATALOG=cu.CONSTRAINT_CATALOG\n")
                .append(" and tc.CONSTRAINT_SCHEMA=cu.CONSTRAINT_SCHEMA\n")
                .append(" and tc.CONSTRAINT_NAME=cu.CONSTRAINT_NAME\n")
                .append(" and tc.TABLE_NAME=cu.TABLE_NAME");
        List<String> conditions = new ArrayList<>();
        List<String> params = new ArrayList<>();
        String[][] whereCond = new String[][]{
                new String[]{"tc.CONSTRAINT_TYPE", "UNIQUE","="},
                new String[]{"cu.CONSTRAINT_CATALOG", catalog}, new String[]{"cu.CONSTRAINT_SCHEMA", schemaPattern},
                new String[]{"cu.TABLE_NAME", tableNamePattern}};
        generateConditions(whereCond,conditions,params);
        return executeQuery(sb, params, conditions, false);
    }

    @Override
    public ResultSet getTables(String catalog, String schemaPattern, String tableNamePattern, String[] types) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT * FROM information_schema.tables");
        List<String> conditions = new ArrayList<>();
        List<String> params = new ArrayList<>();
        String[][] whereCond = new String[][]{
                new String[]{"TABLE_TYPE", "BASE TABLE","="},
                new String[]{"TABLE_CATALOG", catalog}, new String[]{"TABLE_SCHEMA", schemaPattern}, new String[]{"TABLE_NAME", tableNamePattern}};
        generateConditions(whereCond,conditions,params);
        return executeQuery(sb, params, conditions, false);
//        return super.getTables(catalog, schemaPattern, tableNamePattern, types);
    }
}

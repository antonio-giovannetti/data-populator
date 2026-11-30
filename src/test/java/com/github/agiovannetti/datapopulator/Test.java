package com.github.agiovannetti.datapopulator;


import com.github.agiovannetti.datapopulator.dml.column.AbstractColumnFeeder;
import com.github.agiovannetti.datapopulator.dml.column.ColumnMatcher;
import com.github.agiovannetti.datapopulator.dml.column.RandomColumnFeeder;
import com.github.agiovannetti.datapopulator.dml.column.SetColumnFeeder;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import com.github.agiovannetti.datapopulator.metadata.parser.MetadataReader;
import com.github.agiovannetti.datapopulator.utils.IncludeExportTable;
import com.github.agiovannetti.datapopulator.utils.TableMetaHolder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.SetUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.junit.jupiter.api.BeforeAll;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/**
* Created by antonio on 07/07/17.
*/
public class Test {

    private static Properties properties;

    private Connection doCreateConnection(String url, String username, String password) throws  Exception{
        System.out.printf("Creating connection %s with username %s\n", url, username);
        final Connection conn = DriverManager.getConnection(url,username,password);
        return conn;
    }

    protected Connection oracleConnection(String url, String username, String password) throws  Exception {
        Class.forName("oracle.jdbc.OracleDriver");
//        String connection = "jdbc:oracle:thin:@//localhost:21521/XE";
        url = ObjectUtils.defaultIfNull(url,properties.getProperty("url"));
        username = ObjectUtils.defaultIfNull(username,properties.getProperty("username"));
        password = ObjectUtils.defaultIfNull(password,properties.getProperty("password"));
        final Connection conn = doCreateConnection(url,username,password);
        conn.setAutoCommit(false);
        return conn;
    }

    protected Connection oracleConnection() throws  Exception {
        return oracleConnection(null,null,null);
    }
    protected Connection mariadbConnection() throws  Exception {
        Class.forName("org.mariadb.jdbc.Driver");
        String connection = "jdbc:mariadb://localhost:3306/dm";
        final Connection conn = doCreateConnection(connection,"dm","dm");
        conn.setAutoCommit(false);
        return conn;
    }
    protected Connection h2Connection(String schema,String url, String username, String password) throws  Exception {
        Class.forName("org.h2.Driver");
        schema = ObjectUtils.defaultIfNull(schema,properties.getProperty("schema"));
        url = ObjectUtils.defaultIfNull(url,properties.getProperty("url"));
        username = ObjectUtils.defaultIfNull(username,properties.getProperty("username"));
        password = ObjectUtils.defaultIfNull(password,properties.getProperty("password"));
        if (schema!=null) {
            url +=";SCHEMA=" + schema;
        }
        final Connection conn = doCreateConnection(url,username,password);
        return conn;
    }
    protected Connection h2Connection() throws  Exception {
        return h2Connection(null,null,null,null);

    }

    protected Connection pgConnection() throws  Exception {
        Class.forName("org.postgresql.Driver");
        String connection = "jdbc:postgresql://localhost:5432/dm";
        final Connection conn = doCreateConnection(connection,"dm","dm");
        conn.setAutoCommit(false);
        return conn;
    }

    protected Connection mssqlConnection() throws  Exception {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        String connection = "jdbc:sqlserver://localhost:1433;encrypt=true;trustServerCertificate=true;";
        final Connection conn = doCreateConnection(connection,"dm","AAaa1234");
        conn.setAutoCommit(false);
        return conn;
    }


    @BeforeAll
    private static void initProperties() throws Exception {
//        Class.forName("org.h2.Driver");
//        Class.forName("oracle.jdbc.driver.OracleDriver");
        properties = new Properties();
        properties.load(Test.class.getResourceAsStream("/test.properties"));
//        String url = properties.getProperty("url");
//        String username = properties.getProperty("username");
//        System.out.printf("creating connection %s with username %s\n", url, username);
//        conn = DriverManager.getConnection(url, username, properties.getProperty("password"));



    }


    @org.junit.jupiter.api.Test
    public void testMariadb() throws Exception {
        Connection conn = mariadbConnection();
        doTest(conn,"DM");
    }


    @org.junit.jupiter.api.Test
    public void testH2() throws Exception {
        Connection conn = h2Connection();
        doTest(conn,"PUBLIC");
    }

    @org.junit.jupiter.api.Test
    public void testOracle() throws Exception {
        Connection conn = oracleConnection();
        DbOptions op = DbOptions.Builder.instance(conn).setSchemaPattern("EFIM").build();
        new MetadataReader(op);
//        doTest(conn,"CS_IMMOBILI");
    }

    @org.junit.jupiter.api.Test
    public void testPostgres() throws Exception {
        Connection conn = pgConnection();
        doTest(conn,"DM");
    }


    @org.junit.jupiter.api.Test
    public void testHierarchy() throws Exception {
        Connection conn = oracleConnection();
        FileInputStream fis = new FileInputStream("/home/antonio/dxc/sogei-tesoro/as_is/workspace/nuovosistemaimmobili/test_support/src/main/resources/metadata_CS_IMMOBILI.ser");
        Map<String, TableMetaData> metadata = (Map<String, TableMetaData>) new ObjectInputStream(fis).readObject();
        IncludeExportTable et = new IncludeExportTable(metadata);
        TableMetaData tm = metadata.get("CS_IMMOBILI.D_SOGGETTI");
        if (tm!=null) {
            TableMetaHolder.TableMetaBean tmb = new TableMetaHolder.TableMetaBean(tm);
            tmb.addIds(Arrays.asList(new BigDecimal(4894),new BigDecimal(11548),new BigDecimal(3372),new BigDecimal(11511)));
            et.fillHierarchy(tmb,conn);

        }
    }




    public void doTest(Connection conn, String schema) throws Exception {
       final String tablename = "DM_FIELD";
//        createTable(conn,tablename);
       DbOptions op = DbOptions.Builder.instance(conn)
//                       .setTableNamePattern("DM_NUMBERS")
//               .setCatalogPattern("")
               .setTableNamePattern("D_SOGGETTI")
               .setExcludeTableNamePattern("databasechangelog.*|T_*|DM_LABEL")
               .setSchemaPattern(schema)
//               .setSchemaPattern("BBRANQUINHO")

               .build();
//       new MetadataPrinter(conn.getMetaData(), MetadataPrinter.DBimpl.H2).print();
       FeedOptions fo = FeedOptions.Builder.newInstance()
               .defaultRowsToCreate(5)
//               .registerRowNumber("DM_TABLE",5)
//               .setRowNumberStrategy(new RangeRowStrategy(1,10))
               .simulate(false)
               .defaultPkGenerationStrategy(FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT)
//               .registerColumnFeeder(DefaultColumnMatcher.INSTANCE,
//                new AbstractColumnFeeder<Long>() {
//                   @Override
//                   public Long generateValue(TableMetaData tableMetaData, ColumnMetaData columnMetaData, Connection connection, AbstractDbDriver dbDriver) {
//                       return 26L;
//                   }
//               })
//               .registerColumnFeeder(new AbstractColumnFeeder(null, Pattern.compile("remark")) {
//                   @Override
//                   public Object generateValue(TableMetaData tableMetaData, ColumnMetaData columnMetaData, Connection connection, AbstractDbDriver dbDriver) {
//                       return "Remark"+System.currentTimeMillis();
//                   }
//               })
               .build();

//        new MockDatabaseCreator(conn).keycloak();

       new TableDataPopulator(op);
//               .process(fo);

//       new TableDataPopulator(conn,"DM").process(false);
       conn.rollback();
   }


    @org.junit.jupiter.api.Test
    public void populate1() throws Exception{
        Connection conn = h2Connection();
        LiquibaseMockDatabaseCreator cr = new LiquibaseMockDatabaseCreator(conn);
//        cr.ddl("bbranquinho/changelog.xml");
        cr.ddl(new File("src/main/resources/siconbep/lb-h2.xml"));
//        cr.ddl("immorerira/changelog.xml");
        DbOptions op = DbOptions.Builder.instance(conn)
//                       .setTableNamePattern("DM_NUMBERS")
//               .setCatalogPattern("")
                .setExcludeTableNamePattern("databasechangelog.*")
               .setSchemaPattern("PUBLIC")

                .build();
        FeedOptions fo = FeedOptions.Builder.newInstance()
                .registerColumnFeeder(new ColumnMatcher() {
                    @Override
                    public int matches(TableMetaData tableMetaData, ColumnMetaData columnMetaData) {
                        return columnMetaData.getColumnName().equalsIgnoreCase("DEMANIO") ? 1 : 0;
                    }
                }, new SetColumnFeeder<Object>(SetUtils.hashSet("AER","MAR", "ETE", "FRS") ))
                .defaultRowsToCreate(5)
//               .setRowNumberStrategy(new RangeRowStrategy(1,10))
                .simulate(false)
                .defaultPkGenerationStrategy(FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT)
                .build();
        new TableDataPopulator(op).process(fo);
//        conn.rollback();
        conn.commit();

    }



    @org.junit.jupiter.api.Test
    public void serviceLoader() {
        ServiceLoader<AbstractDbDriver> drivers = ServiceLoader.load(AbstractDbDriver.class);
        for (AbstractDbDriver d:drivers) {
            System.out.printf("Registered SQL driver: %s\n",d);
        }
    }






}
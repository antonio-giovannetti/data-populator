package com.github.agiovannetti.datapopulator;

import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseConnection;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import liquibase.resource.FileSystemResourceAccessor;
import liquibase.resource.ResourceAccessor;

import java.io.File;
import java.sql.Connection;

public class LiquibaseMockDatabaseCreator {
    private Connection connection;
    public LiquibaseMockDatabaseCreator(Connection connection) {
        this.connection = connection;
    }
    public void ddl(File changelog) {
        try {
//            String changelog = "keycloak/jpa-changelog-master.xml";
//            String changelog = "bbranquinho/changelog.xml";
            DatabaseConnection conn = new JdbcConnection(connection);
            Database db = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(conn);
            File parent = changelog.getParentFile();
            ResourceAccessor ra = new FileSystemResourceAccessor(parent);
//        uv.visit();
//            System.out.printf("Changesets: %s\n",cl.getChangeSets().size());
            Liquibase liquibase = new Liquibase(changelog.getName(), ra, db);
            liquibase.update((String)null);
//            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ddl(String changelog) {
        try {
//            String changelog = "keycloak/jpa-changelog-master.xml";
//            String changelog = "bbranquinho/changelog.xml";
            DatabaseConnection conn = new JdbcConnection(connection);
            Database db = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(conn);
            ResourceAccessor ra = new ClassLoaderResourceAccessor(LiquibaseMockDatabaseCreator.class.getClassLoader());
//        uv.visit();
//            System.out.printf("Changesets: %s\n",cl.getChangeSets().size());
                Liquibase liquibase = new Liquibase(changelog, ra, db);
                liquibase.update((String)null);
//            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}

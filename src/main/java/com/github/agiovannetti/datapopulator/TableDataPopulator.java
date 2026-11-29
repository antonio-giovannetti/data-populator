package com.github.agiovannetti.datapopulator;

import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import com.github.agiovannetti.datapopulator.metadata.parser.MetadataReader;
import com.github.agiovannetti.datapopulator.misc.LogUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TableDataPopulator {
    public static final Logger logger = LoggerFactory.getLogger(TableDataPopulator.class);

    private DbOptions options;
    private DatabaseMetaData metadata;
    private AbstractDbDriver dbDriver;
    private StringBuilder undo = new StringBuilder();
    private MetadataReader mdReader;


    public TableDataPopulator(DbOptions options) throws SQLException{
        init(options);
    }

    public TableDataPopulator(Connection connection, String schema) throws SQLException{
        this(DbOptions.Builder.instance(connection).setSchemaPattern(schema).build());
    }


    private void logMetadata() throws InvocationTargetException, IllegalAccessException, SQLException {
        Class<? extends DatabaseMetaData> cl = metadata.getClass();
        for (Method m : cl.getMethods()) {
            if (m.getReturnType().equals(ResultSet.class) && m.getParameters().length==0) {
                ResultSet rs = (ResultSet) m.invoke(metadata);
                LogUtils.printResultset(Level.TRACE, logger, m.getName(),rs,new String[]{"SQL","TABLE_CATALOG","TABLE_SCHEMA"});
                rs.close();
            }
        }
    }



    private void init(DbOptions options) throws SQLException {
        this.options = options;
        this.metadata = options.connection.getMetaData();
        System.out.printf("DB metadata: %s [%s.%s]\n",
                metadata.getDatabaseProductName(),
                metadata.getDatabaseMajorVersion(),
                metadata.getDatabaseMinorVersion());

        mdReader = new MetadataReader(options);
        dbDriver = mdReader.getDbDriver();
        mdReader.logTableData();

    }


    public void process(boolean simulate)  {
        FeedOptions fo = FeedOptions.Builder.newInstance().simulate(simulate).build();
        process(fo);
    }

    public void process(FeedOptions feedOptions)  {
//        feedOptions.columnFeeders.values().forEach(cf -> cf.dbDriver(dbDriver));
        // Populate first tables with fks
        mdReader.getTableMap().values().stream().sorted((t1,t2) ->
                NumberUtils.compare(t2.fks.size(), t1.fks.size())
        ).forEach(t -> {
            try {
                new TableProcessor(t).process(feedOptions, options.connection, undo, dbDriver);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
        System.out.printf("Undo statement:\n%s\n",undo.toString());
    }

}

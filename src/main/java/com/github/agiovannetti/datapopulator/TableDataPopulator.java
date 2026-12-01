package com.github.agiovannetti.datapopulator;

import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import com.github.agiovannetti.datapopulator.metadata.parser.MetadataReader;
import com.github.agiovannetti.datapopulator.misc.LogUtils;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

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

    private Optional<File> processUndo() {
        try {
            File tmp = File.createTempFile("dp_undo", ".sql");
            FileUtils.write(tmp, undo.toString(), StandardCharsets.UTF_8);
            return Optional.of(tmp);
        } catch (IOException e) {
            System.out.printf("Undo statement:\n%s\n",undo.toString());
//            throw new RuntimeException(e);
            return Optional.empty();
        }
    }

    public void process(FeedOptions feedOptions)  {
//        feedOptions.columnFeeders.values().forEach(cf -> cf.dbDriver(dbDriver));
        // Populate referenced (parent) tables before the tables that reference them
        parentsFirst(mdReader.getTableMap().values()).forEach(t -> {
            try {
                new TableProcessor(t).process(feedOptions, options.connection, undo, dbDriver);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
        processUndo().ifPresent( f -> {
            System.out.printf("Undo file created: %s\n", f.getAbsolutePath());
        });
    }

    /**
     * Orders tables so that every table comes after the tables its FKs reference.
     * Self-references are ignored. Tables caught in an FK cycle are emitted in input order
     * once no ready table remains; the cycle guard in AbstractTableFeeder handles them.
     */
    static List<TableMetaData> parentsFirst(Collection<TableMetaData> tables) {
        Map<String, TableMetaData> remaining = new LinkedHashMap<>();
        for (TableMetaData t : tables) remaining.put(t.tInfo.toString(), t);
        Set<String> done = new HashSet<>();
        List<TableMetaData> ordered = new ArrayList<>();
        while (!remaining.isEmpty()) {
            Iterator<TableMetaData> it = remaining.values().iterator();
            TableMetaData next = null;
            while (it.hasNext()) {
                TableMetaData candidate = it.next();
                if (parentsOf(candidate, remaining.keySet()).stream().allMatch(done::contains)) {
                    next = candidate;
                    break;
                }
            }
            if (next == null) {
                next = remaining.values().iterator().next();
                logger.warn("Circular FK between tables, populating {} without its parents first", next.tInfo);
            }
            remaining.remove(next.tInfo.toString());
            done.add(next.tInfo.toString());
            ordered.add(next);
        }
        return ordered;
    }

    private static Set<String> parentsOf(TableMetaData t, Set<String> candidates) {
        Set<String> parents = new HashSet<>();
        if (t.fks == null) return parents;
        for (FkMetaData fk : t.fks) {
            String p = fk.parentTable.tInfo.toString();
            if (!p.equals(t.tInfo.toString()) && candidates.contains(p)) parents.add(p);
        }
        return parents;
    }

}

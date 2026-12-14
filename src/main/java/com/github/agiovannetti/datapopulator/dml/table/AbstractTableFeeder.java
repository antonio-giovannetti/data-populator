package com.github.agiovannetti.datapopulator.dml.table;

import com.github.agiovannetti.datapopulator.FeedOptions;
import com.github.agiovannetti.datapopulator.dml.SQLSelectUtils;
import com.github.agiovannetti.datapopulator.dml.SQLUpdateUtils;
import com.github.agiovannetti.datapopulator.dml.column.AbstractColumnFeeder;
import com.github.agiovannetti.datapopulator.dml.column.ColumnFeederFactory;
import com.github.agiovannetti.datapopulator.dml.column.fk.IFkFeeder;
import com.github.agiovannetti.datapopulator.dml.column.pk.CommonPkGenerator;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.UniqueConstraint;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.*;

public abstract class AbstractTableFeeder {
    public static final Logger logger = LoggerFactory.getLogger(AbstractTableFeeder.class);
    protected FeedOptions feedOptions;
    protected TableMetaData tableMetaData;
    protected Connection connection;
    protected StringBuilder undo;
    protected AbstractDbDriver dbDriver;

    public AbstractTableFeeder(){}

    private AbstractTableFeeder setFeedOptions(FeedOptions feedOptions) {
        this.feedOptions = feedOptions;
        return this;
    }

    private AbstractTableFeeder setTableMetaData(TableMetaData tableMetaData) {
        this.tableMetaData = tableMetaData;
        return this;
    }

    private AbstractTableFeeder setConnection(Connection connection) {
        this.connection = connection;
        return this;
    }

    private AbstractTableFeeder setUndo(StringBuilder undo) {
        this.undo = undo;
        return this;
    }

    public AbstractTableFeeder setDbDriver(AbstractDbDriver dbDriver) {
        this.dbDriver = dbDriver;
        return this;
    }

    public static AbstractTableFeeder findFeeder(FeedOptions options, TableMetaData tableMetaData, Connection connection, StringBuilder undo, AbstractDbDriver dbDriver) {
        ServiceLoader<AbstractTableFeeder> sl = ServiceLoader.load(AbstractTableFeeder.class);
        AbstractTableFeeder out = null;
        for (AbstractTableFeeder f:sl) {
            out = f;
            if (f.matches(tableMetaData)>out.matches(tableMetaData)) {
                out = f;
            }
        }
        out.setFeedOptions(options).setTableMetaData(tableMetaData).setConnection(connection).setUndo(undo).setDbDriver(dbDriver);
        return out;
    }

    public static Integer findRowNumberByTable(FeedOptions options, TableMetaData tableMetaData) {
        if (options.rowNumberStrategies!=null) {
            return options.rowNumberStrategies.entrySet().stream().filter(rn -> rn.getKey().matcher(tableMetaData.tInfo.toString()).matches())
                    .findFirst().map(Map.Entry::getValue).orElse(null);

        }
        return null;
    }

    private void logParams(Map<ColumnMetaData, Object> values, TableMetaData tableMetaData) {
        if (!logger.isTraceEnabled()) return;
        StringBuilder par = new StringBuilder("SQL params for table ");
        par.append(tableMetaData.tInfo.toString()).append('\n');
        for (Map.Entry<ColumnMetaData,Object> e: values.entrySet()) {
            par.append('\t').append(e.getKey().getColumnName()).append(" => ").append(e.getValue()).append('\n');
        }
        logger.trace(par.toString());
    }



    protected void executeInsert(Connection connection, TableMetaData tableMetaData, Map<ColumnMetaData, Object> values, Set<ColumnMetaData> exclude) {
        String sql = SQLUpdateUtils.generateInsert(tableMetaData,exclude, dbDriver);
        logger.trace(sql);
        try {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            int skipped = 0;
            for (int i = 0; i < tableMetaData.columns.length; i++) {
                ColumnMetaData cd = tableMetaData.columns[i];
                if (exclude.contains(cd)) {
                    skipped++;
                    continue;
                }
                fillValue(i-skipped+1, statement,values.get(cd), cd);
            }
            logParams(values, tableMetaData);
            if (!feedOptions.simulate) {
                int affectedRows = statement.executeUpdate();
                if (affectedRows!=0) {
                    SQLUpdateUtils.logRevertScript(statement.getGeneratedKeys(), tableMetaData, values, undo,connection,dbDriver);

                }
                statement.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }


    /**
     * Binds NULL. For user-defined STRUCT columns (e.g. Oracle MDSYS.SDO_GEOMETRY) the driver
     * needs the type name, otherwise setObject(null) is sent as CHAR and the insert fails (ORA-00932).
     */
    private static void setNullValue(int index, PreparedStatement statement, ColumnMetaData columnMetaData) throws SQLException {
        int type = columnMetaData.getSqlType();
        String typeName = columnMetaData.getMetadataValue("TYPE_NAME", String.class);
        if (type == Types.STRUCT && typeName != null && !typeName.isEmpty()) {
            statement.setNull(index, type, typeName);
        } else {
            statement.setObject(index, null);
        }
    }

    protected void fillValue(int index, PreparedStatement statement, Object v, ColumnMetaData columnMetaData) throws SQLException {
        // Applied here, not only in generateColumnValue, so values copied from parent rows
        // (FK, PK, unique) also fit the target column.
        v = autotrim(v, columnMetaData);
        if (v==null) {
            setNullValue(index, statement, columnMetaData);
            return;
        }
        int type = columnMetaData.getSqlType();
        logger.trace("Value: {}-{}, index:{}, type:{}",v,v.getClass(), index, type);
        statement.setObject(index,v);
//        switch (type) {
////            case Types.CHAR:
//            case Types.TIME:
//                statement.setTime(index,(Time)v); break;
//            case Types.DOUBLE:
//            case Types.DECIMAL:
//                statement.setDouble(index,(Double)v); break;
//            case Types.VARCHAR:
//                statement.setString(index,v.toString()); break;
//            case Types.BIGINT:
//                statement.setLong(index,(Long)v); break;
//            case Types.BIT:
//            case Types.BOOLEAN:
//                statement.setBoolean(index,(Boolean) v); break;
//            case Types.DATE:
//                statement.setDate(index,(Date) v); break;
//            case Types.INTEGER:
////            case Types.NUMERIC:
//                statement.setInt(index,(Integer) v); break;
//            default:
//                throw new RuntimeException(String.format("Insert-Unmanaged type for col: %s, val: %s, index: %s", columnMetaData, v,index));
//        }

    }

    private Object autotrim(Object v ,ColumnMetaData columnMetaData) {
        if (v==null) return null;
        // TODO: complete implementation
        // maxLen <= 0 means the driver did not report a size (e.g. MariaDB), so nothing to trim to.
        if (v instanceof String && columnMetaData.getMaxLen() > 0) {
            return StringUtils.substring(v.toString(),0,columnMetaData.getMaxLen());
        }
        return v;
    }

    /**
     *
     * @param tableMetaData
     * @return
     */
    protected abstract int matches(TableMetaData tableMetaData);

    private Object generateColumnValue(ColumnMetaData cd) {
        AbstractColumnFeeder cf = ColumnFeederFactory.DEFAULT.findColumnFeeder(feedOptions, tableMetaData, cd);
        Object raw = cf.generateValue(tableMetaData, cd, connection, dbDriver);
        return autotrim(raw, cd);

    }

    private FkMetaData findFk(ColumnMetaData cd) {
        for (FkMetaData fk:tableMetaData.fks) {
            for (ColumnMetaData[] cds: fk.columnMetaData) {
                if (ArrayUtils.contains(cds,cd)) return fk;
            }
        }
        throw new RuntimeException("Unable to find fk for column " + tableMetaData.tInfo.toSql() + "." + cd.getColumnName());
    }

    private void processUniques(Map<ColumnMetaData, Object> values) throws SQLException {
        if (tableMetaData.uniqueConstraints !=null) {
            for (UniqueConstraint uq: tableMetaData.uniqueConstraints) {
                Map<ColumnMetaData, Object> subset = new HashMap<>();
                for (ColumnMetaData cd :uq.columns) {
                    // A column already present with null (e.g. a nullable self-FK left empty on purpose)
                    // must stay null; only generate when the column was not set at all.
                    Object v = values.containsKey(cd) ? values.get(cd) : generateColumnValue(cd);
                    subset.put(cd, v);
                }
                int i=0;
                while ((!feedOptions.simulate && i<2) && SQLSelectUtils.testExisting(connection, tableMetaData, subset,dbDriver)) {
                    for (ColumnMetaData cd :uq.columns) {
                        Object v;
                        if (cd.isFk()) {
                            FkMetaData fk = findFk(cd);
                            IFkFeeder cf = ColumnFeederFactory.DEFAULT.findFKColumnFeeder(feedOptions, tableMetaData, fk);
                            Map<ColumnMetaData, Object> res = cf.generateValues(connection,undo,dbDriver);
                            v = res.get(cd);
                        } else {
                            v = generateColumnValue(cd);
                        }
                        subset.put(cd,v);
                    }
                    if (i++>100) {
                        throw new RuntimeException("Unable to generate unique value for constraint " + uq.name +
                                ";\nPlease implement custom feeder");
                    };
                }
                values.putAll(subset);
            }
        }
    }

    /**
     * Tables whose row insertion is currently in progress on this thread, outermost first.
     * A table re-entered while still being inserted means its FK chain is circular and
     * would recurse forever (its row cannot be written until its parents exist).
     */
    private static final ThreadLocal<Deque<String>> INSERTS_IN_PROGRESS = ThreadLocal.withInitial(ArrayDeque::new);

    private static boolean isInProgress(TableMetaData table) {
        return INSERTS_IN_PROGRESS.get().contains(table.tInfo.toString());
    }

    /** fkcol[1] is the column of the child (this) table, see DefaultFkFeeder.populateFkValue. */
    private static boolean allFkColumnsNullable(FkMetaData fk) {
        for (ColumnMetaData[] fkcol : fk.columnMetaData) {
            if (!fkcol[1].isNullable()) return false;
        }
        return true;
    }

    protected Map<ColumnMetaData, Object> doInsertRow(Connection connection) throws SQLException {
        Deque<String> inProgress = INSERTS_IN_PROGRESS.get();
        String key = tableMetaData.tInfo.toString();
        if (inProgress.contains(key)) {
            throw new RuntimeException("Circular foreign key chain: " + String.join(" -> ", inProgress) + " -> " + key
                    + ". Make one FK nullable or pre-populate one of these tables.");
        }
        inProgress.addLast(key);
        try {
            return doInsertRowUnguarded(connection);
        } finally {
            inProgress.removeLast();
        }
    }

    private Map<ColumnMetaData, Object> doInsertRowUnguarded(Connection connection) throws SQLException {
        Map<ColumnMetaData, Object> values = new HashMap<>();
        if (tableMetaData.fks !=null)
            for (FkMetaData child : tableMetaData.fks) {
//                AbstractTableFeeder feeder = AbstractTableFeeder.findFeeder(feedOptions, child.parentTable,connection);
//                feeder.feed();
                if (isInProgress(child.parentTable) && allFkColumnsNullable(child)) {
                    // Circular FK through nullable columns: leave them null instead of recursing.
                    for (ColumnMetaData[] fkcol : child.columnMetaData) values.put(fkcol[1], null);
                    continue;
                }
                IFkFeeder cf = ColumnFeederFactory.DEFAULT.findFKColumnFeeder(feedOptions, tableMetaData, child);
                Map<ColumnMetaData, Object> v = cf.generateValues(connection,undo,dbDriver);
                if (v==null) {
                    logger.error("Unable to fill fk values for {}",tableMetaData.tInfo.tableName );
                } else {
                    values.putAll(v);
                }
            }
        Map<ColumnMetaData, Object> pks = new CommonPkGenerator(connection, tableMetaData, values.keySet(), dbDriver).generate(feedOptions, values);
        if (pks!=null) values.putAll(pks);
        processUniques(values);
        Set<ColumnMetaData> exclude = new HashSet<>();
        for (ColumnMetaData cd: tableMetaData.columns) {
            if (values.containsKey(cd)) continue;
            if (cd.isPk())  {
                continue;
            }
            Object v = generateColumnValue(cd);
            values.put(cd,v);
        }
        executeInsert(connection,tableMetaData,values,exclude);
        logger.info("Table {} processed",tableMetaData.tInfo );
        tableMetaData.writtenRow();
        return values;
    }

    public TableMetaData getTableMetaData() {return tableMetaData;};
    public abstract Map<ColumnMetaData, Object> insertRow() throws SQLException;
}

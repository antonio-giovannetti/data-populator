package com.github.agiovannetti.datapopulator.dml.column.pk;

import com.github.agiovannetti.datapopulator.dml.column.RandomColumnFeeder;
import com.github.agiovannetti.datapopulator.FeedOptions;
import com.github.agiovannetti.datapopulator.dml.SQLSelectUtils;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

public class CommonPkGenerator implements IPkGenerator{
    private final Connection connection;
    private final TableMetaData tableMetaData;
    private final Set<ColumnMetaData> ignore;
    private final AbstractDbDriver dbDriver;

    public CommonPkGenerator(Connection connection, TableMetaData tableMetaData, Set<ColumnMetaData> ignore, AbstractDbDriver dbDriver) {
        this.tableMetaData = tableMetaData;
        this.connection = connection;
        this.ignore = ignore;
        this.dbDriver = dbDriver;
    }
    /**
     * Integer keys: max + 1 (1 when the table is empty).
     * String keys: UUID (truncated to the column length), re-drawn until unused.
     * Other types: random value, re-drawn until unused.
     */
    private Map<ColumnMetaData, Object> generateAutoincrement() throws SQLException {
        Map<ColumnMetaData, Object> out = new HashMap<>();
        for (ColumnMetaData cd : tableMetaData.pks){
            if (ignore.contains(cd)) continue;
            if (isIntegerKey(cd)) {
                long next = SQLSelectUtils.generateMaxValue(connection, tableMetaData, cd, dbDriver) + 1;
                long limit = maxIntegerValue(cd);
                if (next > limit) {
                    throw new RuntimeException(String.format("No room for max+1 in PK %s.%s (value %d, limit %d)",
                            tableMetaData.tInfo, cd.getColumnName(), next, limit));
                }
                out.put(cd, toIntegerType(cd.getSqlType(), next));
            } else if (isStringKey(cd)) {
                out.put(cd, doGeneratePolling(cd, () -> randomUuid(cd)));
            } else {
                out.put(cd, doGeneratePolling(cd));
            }
        }
        return out;
    }

    private static boolean isIntegerKey(ColumnMetaData cd) {
        switch (cd.getSqlType()) {
            case Types.TINYINT: case Types.SMALLINT: case Types.INTEGER: case Types.BIGINT:
                return true;
            case Types.NUMERIC: case Types.DECIMAL:
                Number scale = cd.getMetadataValue("DECIMAL_DIGITS", Number.class);
                return scale != null && scale.intValue() == 0;
            default:
                return false;
        }
    }

    private static boolean isStringKey(ColumnMetaData cd) {
        switch (cd.getSqlType()) {
            case Types.CHAR: case Types.VARCHAR: case Types.LONGVARCHAR:
            case Types.NCHAR: case Types.NVARCHAR: case Types.LONGNVARCHAR:
                return true;
            default:
                return false;
        }
    }

    private static long maxIntegerValue(ColumnMetaData cd) {
        switch (cd.getSqlType()) {
            case Types.TINYINT: return Byte.MAX_VALUE;
            case Types.SMALLINT: return Short.MAX_VALUE;
            case Types.INTEGER: return Integer.MAX_VALUE;
            case Types.BIGINT: return Long.MAX_VALUE;
            default: // NUMERIC/DECIMAL(precision, 0)
                Number precision = cd.getMetadataValue("COLUMN_SIZE", Number.class);
                int p = precision == null ? 18 : Math.min(precision.intValue(), 18);
                return (long) Math.pow(10, p) - 1;
        }
    }

    private static Object toIntegerType(int sqlType, long value) {
        switch (sqlType) {
            case Types.TINYINT: return (byte) value;
            case Types.SMALLINT: return (short) value;
            case Types.INTEGER: return (int) value;
            default: return value; // BIGINT, NUMERIC/DECIMAL
        }
    }

    private static String randomUuid(ColumnMetaData cd) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        int maxLen = cd.getMaxLen();
        return maxLen > 0 && maxLen < uuid.length() ? uuid.substring(0, maxLen) : uuid;
    }

    private Object doGeneratePolling(ColumnMetaData columnMetaData) throws SQLException {
        return doGeneratePolling(columnMetaData, () -> RandomColumnFeeder.random(columnMetaData, tableMetaData, dbDriver));
    }

    private Object doGeneratePolling(ColumnMetaData columnMetaData, Supplier<Object> generator) throws SQLException {
        Object o;
        do {
            o = generator.get();
        } while (SQLSelectUtils.testExisting(connection, tableMetaData, Collections.singletonMap(columnMetaData, o), dbDriver));
        return o;
    }

    private Map<ColumnMetaData, Object> generatePolling() throws SQLException{
        Map<ColumnMetaData, Object> out = new HashMap<>();
        for (ColumnMetaData cd : tableMetaData.pks){
            if (ignore.contains(cd)) continue;
            out.put(cd, doGeneratePolling(cd));
        }
        return out;
    }

    public Map<ColumnMetaData, Object> generate(FeedOptions feedOptions) throws SQLException {
        if (FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT.equals(feedOptions.pkGenerationStrategy)) return  generateAutoincrement();
        if (FeedOptions.PK_GENERATION_STRATEGY.POLLING.equals(feedOptions.pkGenerationStrategy)) return  generatePolling();
        return null;
    }
}

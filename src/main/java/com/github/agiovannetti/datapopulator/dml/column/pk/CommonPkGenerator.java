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

public class CommonPkGenerator implements IPkGenerator{
    private static final int MAX_POLL_ATTEMPTS = 1000;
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
     * String keys: UUID (truncated to the column length).
     * Other types: random values.
     */
    private Map<ColumnMetaData, Object> generateAutoincrement(Map<ColumnMetaData, Object> fixedValues) throws SQLException {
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
            }
        }
        return doGeneratePolling(fixedValues, out, true);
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

    private Map<ColumnMetaData, Object> doGeneratePolling(Map<ColumnMetaData, Object> fixedValues,
                                                          Map<ColumnMetaData, Object> generated,
                                                          boolean autoincrement) throws SQLException {
        Map<ColumnMetaData, Object> key = new HashMap<>();
        for (ColumnMetaData cd : tableMetaData.pks) {
            if (ignore.contains(cd)) {
                if (!fixedValues.containsKey(cd) || fixedValues.get(cd) == null) {
                    throw new IllegalArgumentException("Missing primary key value for " + tableMetaData.tInfo + "." + cd.getColumnName());
                }
                key.put(cd, fixedValues.get(cd));
            }
        }
        for (int attempt = 0; attempt < MAX_POLL_ATTEMPTS; attempt++) {
            for (ColumnMetaData cd : tableMetaData.pks) {
                if (ignore.contains(cd) || (autoincrement && isIntegerKey(cd))) continue;
                Object value = autoincrement && isStringKey(cd)
                        ? randomUuid(cd) : RandomColumnFeeder.random(cd, tableMetaData, dbDriver);
                if (value == null) {
                    throw new IllegalStateException("Unable to generate primary key value for " + tableMetaData.tInfo + "." + cd.getColumnName());
                }
                generated.put(cd, value);
            }
            key.putAll(generated);
            if (!SQLSelectUtils.testExisting(connection, tableMetaData, key, dbDriver)) return generated;
        }
        throw new IllegalStateException("Unable to generate an unused primary key for " + tableMetaData.tInfo
                + " after " + MAX_POLL_ATTEMPTS + " attempts");
    }

    public Map<ColumnMetaData, Object> generate(FeedOptions feedOptions) throws SQLException {
        return generate(feedOptions, Collections.emptyMap());
    }

    /**
     * Generates missing primary key values, checking them together with already supplied values.
     * Values for ignored primary key columns must be supplied in {@code fixedValues}.
     */
    public Map<ColumnMetaData, Object> generate(FeedOptions feedOptions, Map<ColumnMetaData, Object> fixedValues) throws SQLException {
        if (FeedOptions.PK_GENERATION_STRATEGY.IDENTITY.equals(feedOptions.pkGenerationStrategy)) return null;
        boolean hasGeneratedColumn = false;
        for (ColumnMetaData cd : tableMetaData.pks) {
            if (!ignore.contains(cd)) {
                hasGeneratedColumn = true;
                break;
            }
        }
        if (!hasGeneratedColumn) return new HashMap<>();
        if (FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT.equals(feedOptions.pkGenerationStrategy)) return generateAutoincrement(fixedValues);
        if (FeedOptions.PK_GENERATION_STRATEGY.POLLING.equals(feedOptions.pkGenerationStrategy)) return doGeneratePolling(fixedValues, new HashMap<>(), false);
        return null;
    }
}

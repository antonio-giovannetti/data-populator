package com.github.agiovannetti.datapopulator.dml.column;

import com.github.agiovannetti.datapopulator.FeedOptions;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.UUID;

public class RandomColumnFeeder extends AbstractColumnFeeder {
    public static final Logger logger = LoggerFactory.getLogger(RandomColumnFeeder.class);
    private final FeedOptions options;

    private static long[] DATE_RANGE = new long[]{611111111111L,1999999999999L};

    public static Date randomDate(Date min, Date max) {
        return new Date(RandomUtils.nextLong(min.getTime(), max.getTime()));
    }

    public static Time randomTime(Time min, Time max) {
        return new Time(RandomUtils.nextLong(min.getTime(), max.getTime()));
    }

    public static Double randomDouble(double min, double max) {
        return min + (Math.random() * (max - min));
    }

    public static BigDecimal randomBigDecimal(BigDecimal min, BigDecimal max) {
        return BigDecimal.valueOf(randomDouble(min.doubleValue(), max.doubleValue()));
    }


    public static Float randomFloat(Float min, Float max) {
        return min + (float) (Math.random() * (max - min));
    }

    public static Long randomLong(long min, long max) {
        return min + (long) (Math.random() * (max - min));
    }

    public static Integer randomInt(int min, int max) {
        return min + (int) (Math.random() * (max - min));
    }

    public RandomColumnFeeder(FeedOptions options) {
        this.options = options;
    }

    /**
     * Random value that fits NUMERIC(precision, scale) / DECIMAL(precision, scale):
     * at most precision - scale integer digits and scale fraction digits.
     */
    public static BigDecimal randomDecimal(ColumnMetaData columnMetaData) {
        Number precision = columnMetaData.getMetadataValue("COLUMN_SIZE", Number.class);
        Number scale = columnMetaData.getMetadataValue("DECIMAL_DIGITS", Number.class);
        int p = precision == null ? 10 : precision.intValue();
        int s = scale == null ? 0 : Math.max(0, scale.intValue());
        int intDigits = Math.max(0, Math.min(p - s, 15));
        double bound = Math.pow(10, intDigits); // exclusive upper limit
        return BigDecimal.valueOf(Math.random() * bound).setScale(s, RoundingMode.DOWN);
    }

    public static Object random(ColumnMetaData columnMetaData, TableMetaData tableMetaData, AbstractDbDriver dbDriver) {
        int sqlType = columnMetaData.getSqlType();
        Class jType = dbDriver.toJavaType(columnMetaData);
        if ((sqlType==Types.NUMERIC || sqlType==Types.DECIMAL) && Boolean.class!=jType) {
            return randomDecimal(columnMetaData);
        }
        if (Time.class== jType) {
            return new Time(randomLong(DATE_RANGE[0],DATE_RANGE[1]));
        }
        if (Date.class== jType) {
            return new Date(randomLong(DATE_RANGE[0],DATE_RANGE[1]));
        }
        if (Double.class== jType) {
            return randomDouble(1,100);
        }
        if (Float.class== jType) {
            return randomFloat(1f,100f);
        }
        if (UUID.class== jType) {
            return UUID.randomUUID().toString().replaceAll("-", "");
        }
        if (Timestamp.class== jType) {
            return new Timestamp(randomLong(DATE_RANGE[0],DATE_RANGE[1]));
        }
        if (String.class== jType) {
            return RandomStringUtils.randomAlphanumeric(5,50);
        }
        if (Long.class== jType || BigInteger.class== jType) {
            return randomLong(100L,1000000L);
        }
        if (Boolean.class== jType) {
            return RandomUtils.nextBoolean();
        }
        if (Integer.class== jType) {
            return RandomUtils.nextInt(0,1000);
        }
        if (Character.class== jType) {
            return RandomStringUtils.randomAlphabetic(1);
        }
        if (Byte.class== jType) {
            return RandomUtils.nextBytes(1)[0];
        }
        if (byte[].class== jType || char[].class== jType) {
            return RandomStringUtils.random(1000).getBytes(StandardCharsets.UTF_8);
        }
        // Unknown type (e.g. Types.OTHER = 1111 for geometry or vendor types): insert NULL.
        logger.warn("Unmanaged type {}, inserting NULL for table {}, column: {}",
                sqlType, tableMetaData.tInfo, columnMetaData.toString(true));
        return null;
    }

//    @Override
//    public int matches(TableMetaData tableMetaData, ColumnMetaData columnMetaData) {
//        return NumberUtils.INTEGER_ONE;
//    }

    @Override
    public Object generateValue(TableMetaData tableMetaData, ColumnMetaData columnMetaData, Connection connection, AbstractDbDriver dbDriver) {
        return random(columnMetaData,tableMetaData, dbDriver);
    }


 }

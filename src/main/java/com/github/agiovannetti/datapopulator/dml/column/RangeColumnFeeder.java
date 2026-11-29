package com.github.agiovannetti.datapopulator.dml.column;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import org.apache.commons.lang3.NotImplementedException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Time;
import java.sql.Types;

public class RangeColumnFeeder<T> extends AbstractColumnFeeder<T> {

    private final T min;
    private final T max;
    public RangeColumnFeeder(Class<T> clazz, T min, T max) {
        this.min = min;
        this.max = max;
    }


//    private Integer randomInt() {
//        return RandomUtils.nextInt((Integer)min,(Integer)max);
//    }
//
//    private Long randomLong() {
//        return RandomUtils.nextLong((Long)min,(Long)max);
//    }
//
//    private Double randomDouble() {
//        return RandomUtils.nextDouble((Double)min,(Double)max);
//    }
//
//    private Float randomFloat() {
//        return RandomUtils.nextFloat((Float)min,(Float)max);
//    }




    @Override
    @SuppressWarnings("unchecked")
    public T generateValue(TableMetaData tableMetaData, ColumnMetaData columnMetaData, Connection connection, AbstractDbDriver dbDriver) {
        Class t = dbDriver.toJavaType(columnMetaData);
        switch (columnMetaData.getSqlType()) {
            case Types.BIGINT: return (T) RandomColumnFeeder.randomLong((Long)min,(Long)max);
            case Types.DATE: return (T) RandomColumnFeeder.randomDate((Date)min, (Date)max);
            case Types.INTEGER: return (T) RandomColumnFeeder.randomInt((Integer) min, (Integer)max);
            case Types.DECIMAL: return (T) RandomColumnFeeder.randomDouble((Double) min, (Double)max);
            case Types.NUMERIC: return (T) RandomColumnFeeder.randomDouble((Double) min, (Double)max);
            case Types.TIME: return (T) RandomColumnFeeder.randomTime((Time) min, (Time)max);
            case Types.TIMESTAMP: return (T) RandomColumnFeeder.randomDate((Date)min, (Date)max);
            case Types.DOUBLE: return (T) RandomColumnFeeder.randomDouble((Double) min, (Double)max);
            case Types.FLOAT: return (T) RandomColumnFeeder.randomFloat((Float) min, (Float)max);
            default: throw new NotImplementedException("Type " + columnMetaData.getSqlType() + " is not rangeable");
        }

    }
}

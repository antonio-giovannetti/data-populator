package com.github.agiovannetti.datapopulator.dml.column;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import org.apache.commons.lang3.NotImplementedException;

import java.math.BigDecimal;
import java.sql.*;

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
        System.out.printf("Class %s", t);
        try {
        boolean typeCheck = t.isInstance(min) || t.isInstance(max);
        if (!typeCheck) {

//            min = t.getDeclaredConstructor(t).newInstance(min);
//            max = t.getDeclaredConstructor(t).newInstance(max);
            throw new RuntimeException("ClassCastException for %s-%s for columns %s, [min, max]:[%s,%s]"
                    .formatted(t, columnMetaData.getSqlType(), columnMetaData,
                            min!=null ? min.getClass() : null, max!=null ? max.getClass() : null));

        }
            switch (columnMetaData.getSqlType()) {
                case Types.BIGINT:
                    return (T) RandomColumnFeeder.randomLong((Long) min, (Long) max);
                case Types.DATE:
                    return (T) RandomColumnFeeder.randomDate((Date) min, (Date) max);
                case Types.INTEGER:
                    return (T) RandomColumnFeeder.randomInt((Integer) min, (Integer) max);
                case Types.DECIMAL:
                    return (T) RandomColumnFeeder.randomDouble((Double) min, (Double) max);
                case Types.NUMERIC:
                    if (min instanceof Double dMin && max instanceof Double dMax) {
                        return (T) RandomColumnFeeder.randomDouble((Double) min, (Double) max);
                    }
                    if (min instanceof BigDecimal dMin && max instanceof BigDecimal dMax) {
                        return (T) RandomColumnFeeder.randomBigDecimal((BigDecimal) min, (BigDecimal) max);
                    }

                case Types.TIME:
                    return (T) RandomColumnFeeder.randomTime((Time) min, (Time) max);
                case Types.TIMESTAMP:
                    return (T) RandomColumnFeeder.randomDate((Date) min, (Date) max);
                case Types.DOUBLE:
                    return (T) RandomColumnFeeder.randomDouble((Double) min, (Double) max);
                case Types.FLOAT:
                    return (T) RandomColumnFeeder.randomFloat((Float) min, (Float) max);
                default:
                    throw new NotImplementedException("Not rangeable: %s-%s for columns %s, [min, max]:[%s,%s]"
                            .formatted(t, columnMetaData.getSqlType(), columnMetaData,
                                    min!=null ? min.getClass() : null, max!=null ? max.getClass() : null));
            }

        } catch (ClassCastException e) {
            throw new RuntimeException("ClassCastException %s\nfor %s-%s for columns %s"
                    .formatted(e.getMessage(), t, columnMetaData.getSqlType(), columnMetaData));
        }

    }
}

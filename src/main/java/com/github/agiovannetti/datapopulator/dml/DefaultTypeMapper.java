package com.github.agiovannetti.datapopulator.dml;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class DefaultTypeMapper implements TypeMapper {
    public static final Logger logger = LoggerFactory.getLogger(DefaultTypeMapper.class);
    private static Map<Integer, Class> TYPES = new HashMap<>();
    private static Map<Class,Integer> REV_TYPES = new HashMap<>();
    static {
        TYPES.put(Types.BIT, Boolean.class);
        TYPES.put(Types.TINYINT, Byte.class);
        TYPES.put(Types.SMALLINT, Integer.class);
        TYPES.put(Types.INTEGER, Integer.class);
        TYPES.put(Types.BIGINT, Long.class);
        TYPES.put(Types.FLOAT, Float.class);
        TYPES.put(Types.REAL, Double.class);
        TYPES.put(Types.DOUBLE, Double.class);
        TYPES.put(Types.NUMERIC,  BigDecimal.class);
        TYPES.put(Types.DECIMAL, Double.class);
        TYPES.put(Types.CHAR, Character.class);
        TYPES.put(Types.VARCHAR, String.class);
        TYPES.put(Types.LONGVARCHAR, String.class);
        TYPES.put(Types.DATE,  Date.class);
        TYPES.put(Types.TIME, Time.class);
        TYPES.put(Types.TIMESTAMP, Timestamp.class);
        TYPES.put(Types.BINARY, byte[].class);
        TYPES.put(Types.VARBINARY, byte[].class);
        TYPES.put(Types.LONGVARBINARY, byte[].class);
        TYPES.put(Types.NULL, Void.class);
        TYPES.put(Types.OTHER, Void.class);
//        TYPES.put(Types.JAVA_OBJECT, .class);
//        TYPES.put(Types.DISTINCT, .class);
//        TYPES.put(Types.STRUCT, .class);
//        TYPES.put(Types.ARRAY, .class);
        TYPES.put(Types.BLOB,byte[].class);
        TYPES.put(Types.CLOB,char[].class);
//        TYPES.put(Types.CLOB, .class);
//        TYPES.put(Types.REF, .class);
//        TYPES.put(Types.DATALINK, .class);
        TYPES.put(Types.BOOLEAN, Boolean.class);
        TYPES.put(Types.ROWID, String.class);
        TYPES.put(Types.NCHAR, String.class);
        TYPES.put(Types.NVARCHAR, String.class);
        TYPES.put(Types.LONGNVARCHAR, String.class);
        TYPES.put(Types.NCLOB, byte[].class);
//        TYPES.put(Types.SQLXML, .class);
//        TYPES.put(Types.REF_CURSOR, .class);
        TYPES.put(Types.TIME_WITH_TIMEZONE,  Calendar.class);
        TYPES.put(Types.TIMESTAMP_WITH_TIMEZONE, Calendar.class);

        REV_TYPES.put(Boolean.class,Types.BIT );
        REV_TYPES.put(Byte.class,Types.TINYINT );
        REV_TYPES.put(Integer.class,Types.SMALLINT );
        REV_TYPES.put(Integer.class,Types.INTEGER );
        REV_TYPES.put(Long.class,Types.BIGINT );
        REV_TYPES.put(Float.class,Types.FLOAT );
        REV_TYPES.put(Double.class,Types.REAL );
        REV_TYPES.put(Double.class,Types.DOUBLE );
        REV_TYPES.put( BigInteger.class,Types.NUMERIC );
        REV_TYPES.put(Double.class,Types.DECIMAL );
        REV_TYPES.put(Character.class,Types.CHAR );
        REV_TYPES.put(String.class,Types.VARCHAR );
        REV_TYPES.put(String.class,Types.LONGVARCHAR );
        REV_TYPES.put( Date.class,Types.DATE );
        REV_TYPES.put(Time.class,Types.TIME );
        REV_TYPES.put(Timestamp.class,Types.TIMESTAMP );
        REV_TYPES.put(byte[].class,Types.BINARY );
        REV_TYPES.put(byte[].class,Types.VARBINARY );
        REV_TYPES.put(byte[].class,Types.LONGVARBINARY );
        REV_TYPES.put(Void.class,Types.NULL );
        REV_TYPES.put(Void.class,Types.OTHER );
//        REV_TYPES.put(.class,Types.JAVA_OBJECT );
//        REV_TYPES.put(.class,Types.DISTINCT );
//        REV_TYPES.put(.class,Types.STRUCT );
//        REV_TYPES.put(.class,Types.ARRAY );
//        REV_TYPES.put(.class,Types.BLOB );
//        REV_TYPES.put(.class,Types.CLOB );
//        REV_TYPES.put(.class,Types.REF );
//        REV_TYPES.put(.class,Types.DATALINK );
        REV_TYPES.put(Boolean.class,Types.BOOLEAN );
        REV_TYPES.put(String.class,Types.ROWID );
        REV_TYPES.put(String.class,Types.NCHAR );
        REV_TYPES.put(String.class,Types.NVARCHAR );
        REV_TYPES.put(String.class,Types.LONGNVARCHAR );
        REV_TYPES.put(byte[].class,Types.NCLOB );
//        REV_TYPES.put(.class,Types.SQLXML );
//        REV_TYPES.put(.class,Types.REF_CURSOR );
        REV_TYPES.put( Calendar.class,Types.TIME_WITH_TIMEZONE );
        REV_TYPES.put(Calendar.class,Types.TIMESTAMP_WITH_TIMEZONE );
    
    }


    public Class typeToClass(ColumnMetaData columnMetaData) {
        return TYPES.get(columnMetaData.getSqlType());
    }


    public int classToType(Class clazz) {
        Integer out = REV_TYPES.get(clazz);
        if (out==null) throw new RuntimeException("Class "+ clazz + " not supported");
        return out;

    }
    

}

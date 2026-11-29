package com.github.agiovannetti.datapopulator.dml;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface TypeMapper {
    public static final Logger logger = LoggerFactory.getLogger(TypeMapper.class);

    Class typeToClass(ColumnMetaData columnMetaData);


    int classToType(Class clazz);
    

}

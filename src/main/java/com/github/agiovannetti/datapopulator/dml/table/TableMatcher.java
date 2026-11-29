package com.github.agiovannetti.datapopulator.dml.table;

import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import org.apache.commons.lang3.math.NumberUtils;

public interface TableMatcher {
    default int matches(TableMetaData tableMetaData) {
        return NumberUtils.INTEGER_ONE;
    };
}

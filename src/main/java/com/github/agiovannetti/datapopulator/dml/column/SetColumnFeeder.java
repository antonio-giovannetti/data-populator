package com.github.agiovannetti.datapopulator.dml.column;

import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.AbstractDbDriver;
import org.apache.commons.lang3.RandomUtils;

import java.sql.Connection;
import java.util.Set;

public class SetColumnFeeder<T> extends AbstractColumnFeeder<T> {
    private final Set<T> allowedValues;

    public SetColumnFeeder(Set<T> allowedValues) {
        this.allowedValues = allowedValues;
    }

    @Override
    public T generateValue(TableMetaData tableMetaData, ColumnMetaData columnMetaData, Connection connection, AbstractDbDriver dbDriver) {
        if (allowedValues==null || allowedValues.isEmpty()) return null;
        int s = allowedValues.size();
        return allowedValues.stream().skip(RandomUtils.nextLong(0, s)).findFirst().orElse(null);

    }
}

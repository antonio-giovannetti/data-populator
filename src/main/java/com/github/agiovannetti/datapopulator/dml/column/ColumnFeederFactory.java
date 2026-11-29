package com.github.agiovannetti.datapopulator.dml.column;

import com.github.agiovannetti.datapopulator.dml.column.fk.DefaultFkFeeder;
import com.github.agiovannetti.datapopulator.dml.column.fk.IFkFeeder;
import com.github.agiovannetti.datapopulator.FeedOptions;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;

import java.util.HashMap;
import java.util.Map;

public class ColumnFeederFactory {
    public static ColumnFeederFactory DEFAULT = new ColumnFeederFactory();
    private static final Map<ColumnMetaData,AbstractColumnFeeder> FEEDERS = new HashMap();


    public IFkFeeder findFKColumnFeeder(FeedOptions options, TableMetaData tableMetaData, FkMetaData fkMetaData) {
        IFkFeeder out;
        if (options.fkFeeders!=null) {
            out = options.fkFeeders.stream().filter(th ->th.matches(tableMetaData,fkMetaData))
                    .findFirst().orElse(new DefaultFkFeeder(options, tableMetaData,fkMetaData));
        } else {
            out = new DefaultFkFeeder(options, tableMetaData, fkMetaData);
        }
        return out;
    }

    public AbstractColumnFeeder findColumnFeeder(FeedOptions options, TableMetaData tableMetaData, ColumnMetaData columnMetaData) {
        AbstractColumnFeeder out = FEEDERS.get(columnMetaData);
        if (out!=null) return out;
        Map.Entry<ColumnMatcher, AbstractColumnFeeder> eSaved = null;
        if (options.columnFeeders!=null) {
            for (Map.Entry<ColumnMatcher, AbstractColumnFeeder> e: options.columnFeeders.entrySet()) {
                ColumnMatcher newFeeder = e.getKey();
                int score = newFeeder.matches(tableMetaData, columnMetaData);
                if ( score>0 && (eSaved== null || score> eSaved.getKey().matches(tableMetaData,columnMetaData))) {
                    eSaved = e;
                }
            }
        }
        if (eSaved!=null) {
            out = eSaved.getValue();
        } else {
            out = new RandomColumnFeeder(options);
        }
        FEEDERS.put(columnMetaData, out);
        return out;
    }
}

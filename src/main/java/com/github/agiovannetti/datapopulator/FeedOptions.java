package com.github.agiovannetti.datapopulator;

import com.github.agiovannetti.datapopulator.dml.column.AbstractColumnFeeder;
import com.github.agiovannetti.datapopulator.dml.column.ColumnMatcher;
import com.github.agiovannetti.datapopulator.dml.column.fk.IFkFeeder;
import com.github.agiovannetti.datapopulator.dml.column.pk.CommonPkGenerator;
import com.github.agiovannetti.datapopulator.dml.table.AbstractTableFeeder;
import com.github.agiovannetti.datapopulator.dml.table.TableMatcher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class FeedOptions {

    private CommonPkGenerator gen;

    public enum FkStrategy { USE_EXISTING_ELSE_INSERT, FORCE_INSERT, USE_EXISTING_ELSE_ERROR; }
    public enum PK_GENERATION_STRATEGY {AUTOINCREMENT, POLLING, IDENTITY}
    public final PK_GENERATION_STRATEGY pkGenerationStrategy;
    public final boolean simulate;
    public final List<IFkFeeder> fkFeeders;
//    public final List<AbstractColumnFeeder> columnFeeders = new ArrayList<>();
    public final List<AbstractTableFeeder> tableFeeders;
    public final Map<Pattern, Integer> rowNumberStrategies;
    public final Map<ColumnMatcher, AbstractColumnFeeder> columnFeeders;
    public final int rowsToCreate;
    public final FkStrategy fkStrategy;
    public final Map<TableMatcher, CommonPkGenerator> pkGenerators;

    public FeedOptions(PK_GENERATION_STRATEGY pkGenerationStrategy,Map<TableMatcher, CommonPkGenerator> pkGenerators,
                       boolean simulate,List<IFkFeeder> fkFeeders,
                       Map<ColumnMatcher, AbstractColumnFeeder> columnFeeders, List<AbstractTableFeeder> tableFeeders,
                       Map<Pattern, Integer> rowNumberStrategies,
                       int rowsToCreate,FkStrategy fkStrategy) {
        this.pkGenerationStrategy = pkGenerationStrategy;
        this.pkGenerators = pkGenerators;
        this.simulate = simulate;
        this.fkFeeders = fkFeeders;
        this.columnFeeders = columnFeeders;
        this.tableFeeders = tableFeeders;
        this.rowNumberStrategies = rowNumberStrategies;
        this.rowsToCreate = rowsToCreate;
        this.fkStrategy = fkStrategy;
    }



    public static class Builder {
        public Map<TableMatcher, CommonPkGenerator> pkGenerators = new HashMap<>();
        private PK_GENERATION_STRATEGY pkGenerationStrategy=PK_GENERATION_STRATEGY.AUTOINCREMENT;
        private boolean simulate = false;
        private List<IFkFeeder> fkFeeders;
        private Map<ColumnMatcher, AbstractColumnFeeder> columnFeeders = new HashMap<>();
        private List<AbstractTableFeeder> tableHandlers;
        private Map<Pattern, Integer> rowNumberStrategies;
        private int rowsToCreate = 5;
        private FkStrategy fkStrategy = FkStrategy.USE_EXISTING_ELSE_INSERT;
        private Builder(){}
        public static Builder newInstance() {return new Builder();}
        public <T> Builder registerColumnFeeder(ColumnMatcher columnMatcher, AbstractColumnFeeder<T> columnFeeder) {
            if (columnFeeder==null) throw new RuntimeException("ColumnFeeder cannot be null");
            this.columnFeeders.put(columnMatcher,columnFeeder);
            return this;
        }

        public Builder simulate(boolean simulate) {
            this.simulate = simulate;
            return this;
        }

        public Builder addTableHandler(AbstractTableFeeder tableHandler) {
            this.tableHandlers = this.tableHandlers==null ? new ArrayList<>() : this.tableHandlers;
            this.tableHandlers.add(tableHandler);
            return this;
        }

        public Builder defaultRowsToCreate(int rowsToCreate) {
            this.rowsToCreate = rowsToCreate;
            return this;
        }

        public Builder fkStrategy(FkStrategy fkStrategy) {
            this.fkStrategy = fkStrategy;
            return this;
        }

        public Builder registerPkGenerator(TableMatcher tm, CommonPkGenerator pkGen) {
            pkGenerators.put(tm, pkGen);
            return this;
        }


        public Builder addFkFeeder(IFkFeeder fkFeeder) {
            this.fkFeeders = this.fkFeeders == null ? new ArrayList<>() : this.fkFeeders;
            this.fkFeeders.add(fkFeeder);
            return this;
        }

        public Builder defaultPkGenerationStrategy(PK_GENERATION_STRATEGY pkGenerationStrategy) {
            this.pkGenerationStrategy = pkGenerationStrategy;
            return this;
        }

        public FeedOptions build() {
            return new FeedOptions(pkGenerationStrategy,pkGenerators, simulate, fkFeeders, columnFeeders, tableHandlers, rowNumberStrategies, rowsToCreate,fkStrategy);
        }

        public Builder rowsPerTable(String tableRegexPattern, int rows) {
            return this.rowsPerTable(Pattern.compile(tableRegexPattern),rows);
        }

        public Builder rowsPerTable(Pattern tableRegexPattern, int rows) {
            this.rowNumberStrategies = this.rowNumberStrategies == null ? new HashMap<>() : this.rowNumberStrategies;
            this.rowNumberStrategies.put(tableRegexPattern,rows);
            return this;
        }

    }
}

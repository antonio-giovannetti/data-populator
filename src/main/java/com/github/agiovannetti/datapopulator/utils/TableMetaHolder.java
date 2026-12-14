package com.github.agiovannetti.datapopulator.utils;

import lombok.Getter;
import com.github.agiovannetti.datapopulator.metadata.dto.FkMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Stream;


public class TableMetaHolder {
    private Map<String, TableMetaBean> tables = new HashMap<>();

    public TableMetaBean getTable(String tableName) {
        return tables.get(tableName.toLowerCase());
    }

    public Stream<TableMetaBean> tableStream() {
        return tables.values().stream();
    }

    @Getter
    public static class TableMetaBean {
        TableMetaData tableMeta;

        List<Object> ids = new ArrayList<>();

        private boolean generated = false;

        public TableMetaBean(TableMetaData tableMeta) {
            this.tableMeta = tableMeta;
            if (tableMeta.fks!=null) {
                for (FkMetaData fk: tableMeta.fks) {
//                    referencing.add(fk.parentTable);
                }
            }
        }

        public TableMetaData getTableMeta() {
            return tableMeta;
        }

        public boolean isGenerated() {
            return generated;
        }

        public void addIds(Collection<Object> ids) {
            if (ids==null) return;
            for (Object id: ids) {
                if (!this.ids.contains(id)) this.ids.add(id);
            }
        }

        public void addIds(Object[] ids) {
            addIds(Arrays.asList(ids));
        }

        public void setGenerated(boolean generated) {
            this.generated = generated;
        }



        @Override
        public String toString() {
            return String.format("Table %s, ids:%s",tableMeta.tInfo.toSql(), StringUtils.join(ids));
        }
    }

    public void addTableMeta(TableMetaData tm) {
        tables.put(tm.tInfo.tableName.toLowerCase(), new TableMetaBean(tm));
    }

}
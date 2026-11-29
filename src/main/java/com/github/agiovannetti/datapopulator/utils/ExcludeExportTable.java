package com.github.agiovannetti.datapopulator.utils;

import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.MetadataReader;

import java.sql.Connection;
import java.util.Map;

public class ExcludeExportTable extends ExportTable{
    public ExcludeExportTable(MetadataReader metadataReader) {
        super(metadataReader);
    }

    public ExcludeExportTable(Connection srcConn) throws Exception {
        super(srcConn);
    }

    public ExcludeExportTable(Map<String, TableMetaData> metadata) {
        super(metadata);
    }

    @Override
    protected boolean directFilter() {
        return true;
    }
}

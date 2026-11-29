package com.github.agiovannetti.datapopulator.utils;

import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.MetadataReader;

import java.sql.Connection;
import java.util.Map;

public class IncludeExportTable extends ExportTable{
    public IncludeExportTable(MetadataReader metadataReader) {
        super(metadataReader);
    }

    public IncludeExportTable(Connection srcConn) throws Exception {
        super(srcConn);
    }

    public IncludeExportTable(Map<String, TableMetaData> metadata) {
        super(metadata);
    }

    @Override
    protected boolean directFilter() {
        return false;
    }
}

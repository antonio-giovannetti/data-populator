package com.github.agiovannetti.datapopulator.metadata.parser;

import java.sql.*;

public class MetadataAdapter implements DatabaseMetaData {
    private final DatabaseMetaData nativeMetadata;
    protected final Connection connection;

    public MetadataAdapter(Connection connection) throws SQLException {
        this.connection = connection;
        this.nativeMetadata = connection.getMetaData();
    }

    @Override
    public boolean allProceduresAreCallable() throws SQLException {
        return nativeMetadata.allProceduresAreCallable();
    }

    @Override
    public boolean allTablesAreSelectable() throws SQLException {
        return nativeMetadata.allTablesAreSelectable();
    }

    @Override
    public String getURL() throws SQLException {
        return nativeMetadata.getURL();
    }

    @Override
    public String getUserName() throws SQLException {
        return nativeMetadata.getUserName();
    }

    @Override
    public boolean isReadOnly() throws SQLException {
        return nativeMetadata.isReadOnly();
    }

    @Override
    public boolean nullsAreSortedHigh() throws SQLException {
        return nativeMetadata.nullsAreSortedHigh();
    }

    @Override
    public boolean nullsAreSortedLow() throws SQLException {
        return nativeMetadata.nullsAreSortedLow();
    }

    @Override
    public boolean nullsAreSortedAtStart() throws SQLException {
        return nativeMetadata.nullsAreSortedAtStart();
    }

    @Override
    public boolean nullsAreSortedAtEnd() throws SQLException {
        return nativeMetadata.nullsAreSortedAtEnd();
    }

    @Override
    public String getDatabaseProductName() throws SQLException {
        return nativeMetadata.getDatabaseProductName();
    }

    @Override
    public String getDatabaseProductVersion() throws SQLException {
        return nativeMetadata.getDatabaseProductVersion();
    }

    @Override
    public String getDriverName() throws SQLException {
        return nativeMetadata.getDriverName();
    }

    @Override
    public String getDriverVersion() throws SQLException {
        return nativeMetadata.getDriverVersion();
    }

    @Override
    public int getDriverMajorVersion() {
        return nativeMetadata.getDriverMajorVersion();
    }

    @Override
    public int getDriverMinorVersion() {
        return nativeMetadata.getDriverMinorVersion();
    }

    @Override
    public boolean usesLocalFiles() throws SQLException {
        return nativeMetadata.usesLocalFiles();
    }

    @Override
    public boolean usesLocalFilePerTable() throws SQLException {
        return nativeMetadata.usesLocalFilePerTable();
    }

    @Override
    public boolean supportsMixedCaseIdentifiers() throws SQLException {
        return nativeMetadata.supportsMixedCaseIdentifiers();
    }

    @Override
    public boolean storesUpperCaseIdentifiers() throws SQLException {
        return nativeMetadata.storesUpperCaseIdentifiers();
    }

    @Override
    public boolean storesLowerCaseIdentifiers() throws SQLException {
        return nativeMetadata.storesLowerCaseIdentifiers();
    }

    @Override
    public boolean storesMixedCaseIdentifiers() throws SQLException {
        return nativeMetadata.storesMixedCaseIdentifiers();
    }

    @Override
    public boolean supportsMixedCaseQuotedIdentifiers() throws SQLException {
        return nativeMetadata.supportsMixedCaseQuotedIdentifiers();
    }

    @Override
    public boolean storesUpperCaseQuotedIdentifiers() throws SQLException {
        return nativeMetadata.storesUpperCaseQuotedIdentifiers();
    }

    @Override
    public boolean storesLowerCaseQuotedIdentifiers() throws SQLException {
        return nativeMetadata.storesLowerCaseQuotedIdentifiers();
    }

    @Override
    public boolean storesMixedCaseQuotedIdentifiers() throws SQLException {
        return nativeMetadata.storesMixedCaseQuotedIdentifiers();
    }

    @Override
    public String getIdentifierQuoteString() throws SQLException {
        return nativeMetadata.getIdentifierQuoteString();
    }

    @Override
    public String getSQLKeywords() throws SQLException {
        return nativeMetadata.getSQLKeywords();
    }

    @Override
    public String getNumericFunctions() throws SQLException {
        return nativeMetadata.getNumericFunctions();
    }

    @Override
    public String getStringFunctions() throws SQLException {
        return nativeMetadata.getStringFunctions();
    }

    @Override
    public String getSystemFunctions() throws SQLException {
        return nativeMetadata.getSystemFunctions();
    }

    @Override
    public String getTimeDateFunctions() throws SQLException {
        return nativeMetadata.getTimeDateFunctions();
    }

    @Override
    public String getSearchStringEscape() throws SQLException {
        return nativeMetadata.getSearchStringEscape();
    }

    @Override
    public String getExtraNameCharacters() throws SQLException {
        return nativeMetadata.getExtraNameCharacters();
    }

    @Override
    public boolean supportsAlterTableWithAddColumn() throws SQLException {
        return nativeMetadata.supportsAlterTableWithAddColumn();
    }

    @Override
    public boolean supportsAlterTableWithDropColumn() throws SQLException {
        return nativeMetadata.supportsAlterTableWithDropColumn();
    }

    @Override
    public boolean supportsColumnAliasing() throws SQLException {
        return nativeMetadata.supportsColumnAliasing();
    }

    @Override
    public boolean nullPlusNonNullIsNull() throws SQLException {
        return nativeMetadata.nullPlusNonNullIsNull();
    }

    @Override
    public boolean supportsConvert() throws SQLException {
        return nativeMetadata.supportsConvert();
    }

    @Override
    public boolean supportsConvert(int i, int i1) throws SQLException {
        return nativeMetadata.supportsConvert(i, i1);
    }

    @Override
    public boolean supportsTableCorrelationNames() throws SQLException {
        return nativeMetadata.supportsTableCorrelationNames();
    }

    @Override
    public boolean supportsDifferentTableCorrelationNames() throws SQLException {
        return nativeMetadata.supportsDifferentTableCorrelationNames();
    }

    @Override
    public boolean supportsExpressionsInOrderBy() throws SQLException {
        return nativeMetadata.supportsExpressionsInOrderBy();
    }

    @Override
    public boolean supportsOrderByUnrelated() throws SQLException {
        return nativeMetadata.supportsOrderByUnrelated();
    }

    @Override
    public boolean supportsGroupBy() throws SQLException {
        return nativeMetadata.supportsGroupBy();
    }

    @Override
    public boolean supportsGroupByUnrelated() throws SQLException {
        return nativeMetadata.supportsGroupByUnrelated();
    }

    @Override
    public boolean supportsGroupByBeyondSelect() throws SQLException {
        return nativeMetadata.supportsGroupByBeyondSelect();
    }

    @Override
    public boolean supportsLikeEscapeClause() throws SQLException {
        return nativeMetadata.supportsLikeEscapeClause();
    }

    @Override
    public boolean supportsMultipleResultSets() throws SQLException {
        return nativeMetadata.supportsMultipleResultSets();
    }

    @Override
    public boolean supportsMultipleTransactions() throws SQLException {
        return nativeMetadata.supportsMultipleTransactions();
    }

    @Override
    public boolean supportsNonNullableColumns() throws SQLException {
        return nativeMetadata.supportsNonNullableColumns();
    }

    @Override
    public boolean supportsMinimumSQLGrammar() throws SQLException {
        return nativeMetadata.supportsMinimumSQLGrammar();
    }

    @Override
    public boolean supportsCoreSQLGrammar() throws SQLException {
        return nativeMetadata.supportsCoreSQLGrammar();
    }

    @Override
    public boolean supportsExtendedSQLGrammar() throws SQLException {
        return nativeMetadata.supportsExtendedSQLGrammar();
    }

    @Override
    public boolean supportsANSI92EntryLevelSQL() throws SQLException {
        return nativeMetadata.supportsANSI92EntryLevelSQL();
    }

    @Override
    public boolean supportsANSI92IntermediateSQL() throws SQLException {
        return nativeMetadata.supportsANSI92IntermediateSQL();
    }

    @Override
    public boolean supportsANSI92FullSQL() throws SQLException {
        return nativeMetadata.supportsANSI92FullSQL();
    }

    @Override
    public boolean supportsIntegrityEnhancementFacility() throws SQLException {
        return nativeMetadata.supportsIntegrityEnhancementFacility();
    }

    @Override
    public boolean supportsOuterJoins() throws SQLException {
        return nativeMetadata.supportsOuterJoins();
    }

    @Override
    public boolean supportsFullOuterJoins() throws SQLException {
        return nativeMetadata.supportsFullOuterJoins();
    }

    @Override
    public boolean supportsLimitedOuterJoins() throws SQLException {
        return nativeMetadata.supportsLimitedOuterJoins();
    }

    @Override
    public String getSchemaTerm() throws SQLException {
        return nativeMetadata.getSchemaTerm();
    }

    @Override
    public String getProcedureTerm() throws SQLException {
        return nativeMetadata.getProcedureTerm();
    }

    @Override
    public String getCatalogTerm() throws SQLException {
        return nativeMetadata.getCatalogTerm();
    }

    @Override
    public boolean isCatalogAtStart() throws SQLException {
        return nativeMetadata.isCatalogAtStart();
    }

    @Override
    public String getCatalogSeparator() throws SQLException {
        return nativeMetadata.getCatalogSeparator();
    }

    @Override
    public boolean supportsSchemasInDataManipulation() throws SQLException {
        return nativeMetadata.supportsSchemasInDataManipulation();
    }

    @Override
    public boolean supportsSchemasInProcedureCalls() throws SQLException {
        return nativeMetadata.supportsSchemasInProcedureCalls();
    }

    @Override
    public boolean supportsSchemasInTableDefinitions() throws SQLException {
        return nativeMetadata.supportsSchemasInTableDefinitions();
    }

    @Override
    public boolean supportsSchemasInIndexDefinitions() throws SQLException {
        return nativeMetadata.supportsSchemasInIndexDefinitions();
    }

    @Override
    public boolean supportsSchemasInPrivilegeDefinitions() throws SQLException {
        return nativeMetadata.supportsSchemasInPrivilegeDefinitions();
    }

    @Override
    public boolean supportsCatalogsInDataManipulation() throws SQLException {
        return nativeMetadata.supportsCatalogsInDataManipulation();
    }

    @Override
    public boolean supportsCatalogsInProcedureCalls() throws SQLException {
        return nativeMetadata.supportsCatalogsInProcedureCalls();
    }

    @Override
    public boolean supportsCatalogsInTableDefinitions() throws SQLException {
        return nativeMetadata.supportsCatalogsInTableDefinitions();
    }

    @Override
    public boolean supportsCatalogsInIndexDefinitions() throws SQLException {
        return nativeMetadata.supportsCatalogsInIndexDefinitions();
    }

    @Override
    public boolean supportsCatalogsInPrivilegeDefinitions() throws SQLException {
        return nativeMetadata.supportsCatalogsInPrivilegeDefinitions();
    }

    @Override
    public boolean supportsPositionedDelete() throws SQLException {
        return nativeMetadata.supportsPositionedDelete();
    }

    @Override
    public boolean supportsPositionedUpdate() throws SQLException {
        return nativeMetadata.supportsPositionedUpdate();
    }

    @Override
    public boolean supportsSelectForUpdate() throws SQLException {
        return nativeMetadata.supportsSelectForUpdate();
    }

    @Override
    public boolean supportsStoredProcedures() throws SQLException {
        return nativeMetadata.supportsStoredProcedures();
    }

    @Override
    public boolean supportsSubqueriesInComparisons() throws SQLException {
        return nativeMetadata.supportsSubqueriesInComparisons();
    }

    @Override
    public boolean supportsSubqueriesInExists() throws SQLException {
        return nativeMetadata.supportsSubqueriesInExists();
    }

    @Override
    public boolean supportsSubqueriesInIns() throws SQLException {
        return nativeMetadata.supportsSubqueriesInIns();
    }

    @Override
    public boolean supportsSubqueriesInQuantifieds() throws SQLException {
        return nativeMetadata.supportsSubqueriesInQuantifieds();
    }

    @Override
    public boolean supportsCorrelatedSubqueries() throws SQLException {
        return nativeMetadata.supportsCorrelatedSubqueries();
    }

    @Override
    public boolean supportsUnion() throws SQLException {
        return nativeMetadata.supportsUnion();
    }

    @Override
    public boolean supportsUnionAll() throws SQLException {
        return nativeMetadata.supportsUnionAll();
    }

    @Override
    public boolean supportsOpenCursorsAcrossCommit() throws SQLException {
        return nativeMetadata.supportsOpenCursorsAcrossCommit();
    }

    @Override
    public boolean supportsOpenCursorsAcrossRollback() throws SQLException {
        return nativeMetadata.supportsOpenCursorsAcrossRollback();
    }

    @Override
    public boolean supportsOpenStatementsAcrossCommit() throws SQLException {
        return nativeMetadata.supportsOpenStatementsAcrossCommit();
    }

    @Override
    public boolean supportsOpenStatementsAcrossRollback() throws SQLException {
        return nativeMetadata.supportsOpenStatementsAcrossRollback();
    }

    @Override
    public int getMaxBinaryLiteralLength() throws SQLException {
        return nativeMetadata.getMaxBinaryLiteralLength();
    }

    @Override
    public int getMaxCharLiteralLength() throws SQLException {
        return nativeMetadata.getMaxCharLiteralLength();
    }

    @Override
    public int getMaxColumnNameLength() throws SQLException {
        return nativeMetadata.getMaxColumnNameLength();
    }

    @Override
    public int getMaxColumnsInGroupBy() throws SQLException {
        return nativeMetadata.getMaxColumnsInGroupBy();
    }

    @Override
    public int getMaxColumnsInIndex() throws SQLException {
        return nativeMetadata.getMaxColumnsInIndex();
    }

    @Override
    public int getMaxColumnsInOrderBy() throws SQLException {
        return nativeMetadata.getMaxColumnsInOrderBy();
    }

    @Override
    public int getMaxColumnsInSelect() throws SQLException {
        return nativeMetadata.getMaxColumnsInSelect();
    }

    @Override
    public int getMaxColumnsInTable() throws SQLException {
        return nativeMetadata.getMaxColumnsInTable();
    }

    @Override
    public int getMaxConnections() throws SQLException {
        return nativeMetadata.getMaxConnections();
    }

    @Override
    public int getMaxCursorNameLength() throws SQLException {
        return nativeMetadata.getMaxCursorNameLength();
    }

    @Override
    public int getMaxIndexLength() throws SQLException {
        return nativeMetadata.getMaxIndexLength();
    }

    @Override
    public int getMaxSchemaNameLength() throws SQLException {
        return nativeMetadata.getMaxSchemaNameLength();
    }

    @Override
    public int getMaxProcedureNameLength() throws SQLException {
        return nativeMetadata.getMaxProcedureNameLength();
    }

    @Override
    public int getMaxCatalogNameLength() throws SQLException {
        return nativeMetadata.getMaxCatalogNameLength();
    }

    @Override
    public int getMaxRowSize() throws SQLException {
        return nativeMetadata.getMaxRowSize();
    }

    @Override
    public boolean doesMaxRowSizeIncludeBlobs() throws SQLException {
        return nativeMetadata.doesMaxRowSizeIncludeBlobs();
    }

    @Override
    public int getMaxStatementLength() throws SQLException {
        return nativeMetadata.getMaxStatementLength();
    }

    @Override
    public int getMaxStatements() throws SQLException {
        return nativeMetadata.getMaxStatements();
    }

    @Override
    public int getMaxTableNameLength() throws SQLException {
        return nativeMetadata.getMaxTableNameLength();
    }

    @Override
    public int getMaxTablesInSelect() throws SQLException {
        return nativeMetadata.getMaxTablesInSelect();
    }

    @Override
    public int getMaxUserNameLength() throws SQLException {
        return nativeMetadata.getMaxUserNameLength();
    }

    @Override
    public int getDefaultTransactionIsolation() throws SQLException {
        return nativeMetadata.getDefaultTransactionIsolation();
    }

    @Override
    public boolean supportsTransactions() throws SQLException {
        return nativeMetadata.supportsTransactions();
    }

    @Override
    public boolean supportsTransactionIsolationLevel(int i) throws SQLException {
        return nativeMetadata.supportsTransactionIsolationLevel(i);
    }

    @Override
    public boolean supportsDataDefinitionAndDataManipulationTransactions() throws SQLException {
        return nativeMetadata.supportsDataDefinitionAndDataManipulationTransactions();
    }

    @Override
    public boolean supportsDataManipulationTransactionsOnly() throws SQLException {
        return nativeMetadata.supportsDataManipulationTransactionsOnly();
    }

    @Override
    public boolean dataDefinitionCausesTransactionCommit() throws SQLException {
        return nativeMetadata.dataDefinitionCausesTransactionCommit();
    }

    @Override
    public boolean dataDefinitionIgnoredInTransactions() throws SQLException {
        return nativeMetadata.dataDefinitionIgnoredInTransactions();
    }

    @Override
    public ResultSet getProcedures(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getProcedures(s, s1, s2);
    }

    @Override
    public ResultSet getProcedureColumns(String s, String s1, String s2, String s3) throws SQLException {
        return nativeMetadata.getProcedureColumns(s, s1, s2, s3);
    }

    @Override
    public ResultSet getTables(String s, String s1, String s2, String[] strings) throws SQLException {
        return nativeMetadata.getTables(s, s1, s2, strings);
    }

    @Override
    public ResultSet getSchemas() throws SQLException {
        return nativeMetadata.getSchemas();
    }

    @Override
    public ResultSet getCatalogs() throws SQLException {
        return nativeMetadata.getCatalogs();
    }

    @Override
    public ResultSet getTableTypes() throws SQLException {
        return nativeMetadata.getTableTypes();
    }

    @Override
    public ResultSet getColumns(String s, String s1, String s2, String s3) throws SQLException {
        return nativeMetadata.getColumns(s, s1, s2, s3);
    }

    @Override
    public ResultSet getColumnPrivileges(String s, String s1, String s2, String s3) throws SQLException {
        return nativeMetadata.getColumnPrivileges(s, s1, s2, s3);
    }

    @Override
    public ResultSet getTablePrivileges(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getTablePrivileges(s, s1, s2);
    }

    @Override
    public ResultSet getBestRowIdentifier(String s, String s1, String s2, int i, boolean b) throws SQLException {
        return nativeMetadata.getBestRowIdentifier(s, s1, s2, i, b);
    }

    @Override
    public ResultSet getVersionColumns(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getVersionColumns(s, s1, s2);
    }

    @Override
    public ResultSet getPrimaryKeys(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getPrimaryKeys(s, s1, s2);
    }

    @Override
    public ResultSet getImportedKeys(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getImportedKeys(s, s1, s2);
    }

    @Override
    public ResultSet getExportedKeys(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getExportedKeys(s, s1, s2);
    }

    @Override
    public ResultSet getCrossReference(String s, String s1, String s2, String s3, String s4, String s5) throws SQLException {
        return nativeMetadata.getCrossReference(s, s1, s2, s3, s4, s5);
    }

    @Override
    public ResultSet getTypeInfo() throws SQLException {
        return nativeMetadata.getTypeInfo();
    }

    @Override
    public ResultSet getIndexInfo(String s, String s1, String s2, boolean b, boolean b1) throws SQLException {
        return nativeMetadata.getIndexInfo(s, s1, s2, b, b1);
    }

    @Override
    public boolean supportsResultSetType(int i) throws SQLException {
        return nativeMetadata.supportsResultSetType(i);
    }

    @Override
    public boolean supportsResultSetConcurrency(int i, int i1) throws SQLException {
        return nativeMetadata.supportsResultSetConcurrency(i, i1);
    }

    @Override
    public boolean ownUpdatesAreVisible(int i) throws SQLException {
        return nativeMetadata.ownUpdatesAreVisible(i);
    }

    @Override
    public boolean ownDeletesAreVisible(int i) throws SQLException {
        return nativeMetadata.ownDeletesAreVisible(i);
    }

    @Override
    public boolean ownInsertsAreVisible(int i) throws SQLException {
        return nativeMetadata.ownInsertsAreVisible(i);
    }

    @Override
    public boolean othersUpdatesAreVisible(int i) throws SQLException {
        return nativeMetadata.othersUpdatesAreVisible(i);
    }

    @Override
    public boolean othersDeletesAreVisible(int i) throws SQLException {
        return nativeMetadata.othersDeletesAreVisible(i);
    }

    @Override
    public boolean othersInsertsAreVisible(int i) throws SQLException {
        return nativeMetadata.othersInsertsAreVisible(i);
    }

    @Override
    public boolean updatesAreDetected(int i) throws SQLException {
        return nativeMetadata.updatesAreDetected(i);
    }

    @Override
    public boolean deletesAreDetected(int i) throws SQLException {
        return nativeMetadata.deletesAreDetected(i);
    }

    @Override
    public boolean insertsAreDetected(int i) throws SQLException {
        return nativeMetadata.insertsAreDetected(i);
    }

    @Override
    public boolean supportsBatchUpdates() throws SQLException {
        return nativeMetadata.supportsBatchUpdates();
    }

    @Override
    public ResultSet getUDTs(String s, String s1, String s2, int[] ints) throws SQLException {
        return nativeMetadata.getUDTs(s, s1, s2, ints);
    }

    @Override
    public Connection getConnection() throws SQLException {
        return nativeMetadata.getConnection();
    }

    @Override
    public boolean supportsSavepoints() throws SQLException {
        return nativeMetadata.supportsSavepoints();
    }

    @Override
    public boolean supportsNamedParameters() throws SQLException {
        return nativeMetadata.supportsNamedParameters();
    }

    @Override
    public boolean supportsMultipleOpenResults() throws SQLException {
        return nativeMetadata.supportsMultipleOpenResults();
    }

    @Override
    public boolean supportsGetGeneratedKeys() throws SQLException {
        return nativeMetadata.supportsGetGeneratedKeys();
    }

    @Override
    public ResultSet getSuperTypes(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getSuperTypes(s, s1, s2);
    }

    @Override
    public ResultSet getSuperTables(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getSuperTables(s, s1, s2);
    }

    @Override
    public ResultSet getAttributes(String s, String s1, String s2, String s3) throws SQLException {
        return nativeMetadata.getAttributes(s, s1, s2, s3);
    }

    @Override
    public boolean supportsResultSetHoldability(int i) throws SQLException {
        return nativeMetadata.supportsResultSetHoldability(i);
    }

    @Override
    public int getResultSetHoldability() throws SQLException {
        return nativeMetadata.getResultSetHoldability();
    }

    @Override
    public int getDatabaseMajorVersion() throws SQLException {
        return nativeMetadata.getDatabaseMajorVersion();
    }

    @Override
    public int getDatabaseMinorVersion() throws SQLException {
        return nativeMetadata.getDatabaseMinorVersion();
    }

    @Override
    public int getJDBCMajorVersion() throws SQLException {
        return nativeMetadata.getJDBCMajorVersion();
    }

    @Override
    public int getJDBCMinorVersion() throws SQLException {
        return nativeMetadata.getJDBCMinorVersion();
    }

    @Override
    public int getSQLStateType() throws SQLException {
        return nativeMetadata.getSQLStateType();
    }

    @Override
    public boolean locatorsUpdateCopy() throws SQLException {
        return nativeMetadata.locatorsUpdateCopy();
    }

    @Override
    public boolean supportsStatementPooling() throws SQLException {
        return nativeMetadata.supportsStatementPooling();
    }

    @Override
    public RowIdLifetime getRowIdLifetime() throws SQLException {
        return nativeMetadata.getRowIdLifetime();
    }

    @Override
    public ResultSet getSchemas(String s, String s1) throws SQLException {
        return nativeMetadata.getSchemas(s, s1);
    }

    @Override
    public boolean supportsStoredFunctionsUsingCallSyntax() throws SQLException {
        return nativeMetadata.supportsStoredFunctionsUsingCallSyntax();
    }

    @Override
    public boolean autoCommitFailureClosesAllResultSets() throws SQLException {
        return nativeMetadata.autoCommitFailureClosesAllResultSets();
    }

    @Override
    public ResultSet getClientInfoProperties() throws SQLException {
        return nativeMetadata.getClientInfoProperties();
    }

    @Override
    public ResultSet getFunctions(String s, String s1, String s2) throws SQLException {
        return nativeMetadata.getFunctions(s, s1, s2);
    }

    @Override
    public ResultSet getFunctionColumns(String s, String s1, String s2, String s3) throws SQLException {
        return nativeMetadata.getFunctionColumns(s, s1, s2, s3);
    }

    @Override
    public ResultSet getPseudoColumns(String s, String s1, String s2, String s3) throws SQLException {
        return nativeMetadata.getPseudoColumns(s, s1, s2, s3);
    }

    @Override
    public boolean generatedKeyAlwaysReturned() throws SQLException {
        return nativeMetadata.generatedKeyAlwaysReturned();
    }

    @Override
    public long getMaxLogicalLobSize() throws SQLException {
        return nativeMetadata.getMaxLogicalLobSize();
    }

    @Override
    public boolean supportsRefCursors() throws SQLException {
        return nativeMetadata.supportsRefCursors();
    }

//    @Override
//    public boolean supportsSharding() throws SQLException {
//        return nativeMetadata.supportsSharding();
//    }

    @Override
    public <T> T unwrap(Class<T> aClass) throws SQLException {
        return nativeMetadata.unwrap(aClass);
    }

    @Override
    public boolean isWrapperFor(Class<?> aClass) throws SQLException {
        return nativeMetadata.isWrapperFor(aClass);
    }


}

package com.github.agiovannetti.datapopulator.dml.column.pk;

import com.github.agiovannetti.datapopulator.FeedOptions;
import com.github.agiovannetti.datapopulator.dml.SQLSelectUtils;
import com.github.agiovannetti.datapopulator.metadata.dto.ColumnMetaData;
import com.github.agiovannetti.datapopulator.metadata.dto.TableMetaData;
import com.github.agiovannetti.datapopulator.metadata.parser.H2DbDriver;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.Types;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CommonPkGeneratorTest {
    private static FeedOptions options(FeedOptions.PK_GENERATION_STRATEGY strategy) {
        return FeedOptions.Builder.newInstance().defaultPkGenerationStrategy(strategy).build();
    }

    private static ColumnMetaData column(String name, int type, int length) {
        return new ColumnMetaData(name, type, length, false, false, null, true);
    }

    private static TableMetaData table(ColumnMetaData... columns) {
        return new TableMetaData(new TableMetaData.TInfo(null, "PUBLIC", "KEYS"), columns, null);
    }

    @Test
    void autoincrementUsesTheCompleteKeyIncludingFixedValues() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:pk_fixed");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE KEYS (A VARCHAR(1), B VARCHAR(1), PRIMARY KEY (A, B))");
            for (char c : "0123456789abcdef".toCharArray()) {
                statement.execute("INSERT INTO KEYS VALUES ('" + c + "', 'x')");
                if (c != 'f') statement.execute("INSERT INTO KEYS VALUES ('" + c + "', 'y')");
            }
            ColumnMetaData a = column("A", Types.VARCHAR, 1);
            ColumnMetaData b = column("B", Types.VARCHAR, 1);
            TableMetaData table = table(a, b);
            Map<ColumnMetaData, Object> fixed = Collections.singletonMap(b, "y");
            Map<ColumnMetaData, Object> generated = new CommonPkGenerator(connection, table, Set.of(b), new H2DbDriver())
                    .generate(options(FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT), fixed);

            assertEquals(Set.of(a), generated.keySet());
            assertEquals("f", generated.get(a));
            Map<ColumnMetaData, Object> complete = new HashMap<>(fixed);
            complete.putAll(generated);
            assertFalse(SQLSelectUtils.testExisting(connection, table, complete, new H2DbDriver()));
        }
    }

    @Test
    void pollingRegeneratesTheWholeCompositeKeyAfterCollisions() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:pk_poll");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE KEYS (A BOOLEAN, B BOOLEAN, PRIMARY KEY (A, B))");
            statement.execute("INSERT INTO KEYS VALUES (FALSE, FALSE), (FALSE, TRUE), (TRUE, FALSE)");
            ColumnMetaData a = column("A", Types.BOOLEAN, 1);
            ColumnMetaData b = column("B", Types.BOOLEAN, 1);
            Map<ColumnMetaData, Object> generated = new CommonPkGenerator(connection, table(a, b), Collections.emptySet(), new H2DbDriver())
                    .generate(options(FeedOptions.PK_GENERATION_STRATEGY.POLLING));
            assertEquals(Boolean.TRUE, generated.get(a));
            assertEquals(Boolean.TRUE, generated.get(b));
        }
    }

    @Test
    void autoincrementCombinesMaxIntegerWithGeneratedString() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:pk_mixed");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE KEYS (A VARCHAR(1), B INTEGER, PRIMARY KEY (A, B))");
            for (char c : "0123456789abcdef".toCharArray()) {
                statement.execute("INSERT INTO KEYS VALUES ('" + c + "', 5)");
            }
            ColumnMetaData a = column("A", Types.VARCHAR, 1);
            ColumnMetaData b = column("B", Types.INTEGER, 10);
            TableMetaData table = table(a, b);
            Map<ColumnMetaData, Object> generated = new CommonPkGenerator(connection, table, Collections.emptySet(), new H2DbDriver())
                    .generate(options(FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT));
            assertEquals(6, generated.get(b));
            assertEquals(1, ((String) generated.get(a)).length());
            assertFalse(SQLSelectUtils.testExisting(connection, table, generated, new H2DbDriver()));
        }
    }

    @Test
    void allFixedKeyValuesRequireNoGeneration() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:pk_all_fixed")) {
            ColumnMetaData a = column("A", Types.VARCHAR, 1);
            ColumnMetaData b = column("B", Types.VARCHAR, 1);
            CommonPkGenerator generator = new CommonPkGenerator(connection, table(a, b), Set.of(a, b), new H2DbDriver());
            assertTrue(generator.generate(options(FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT)).isEmpty());
        }
    }

    @Test
    void exhaustedKeySpaceFailsInsteadOfLoopingForever() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:pk_full");
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE KEYS (A BOOLEAN PRIMARY KEY)");
            statement.execute("INSERT INTO KEYS VALUES (FALSE), (TRUE)");
            ColumnMetaData a = column("A", Types.BOOLEAN, 1);
            CommonPkGenerator generator = new CommonPkGenerator(connection, table(a), Collections.emptySet(), new H2DbDriver());
            IllegalStateException failure = assertThrows(IllegalStateException.class,
                    () -> generator.generate(options(FeedOptions.PK_GENERATION_STRATEGY.POLLING)));
            assertTrue(failure.getMessage().contains("1000 attempts"));
        }
    }

    @Test
    void missingFixedKeyValueIsRejected() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:pk_missing")) {
            ColumnMetaData a = column("A", Types.VARCHAR, 1);
            ColumnMetaData b = column("B", Types.VARCHAR, 1);
            CommonPkGenerator generator = new CommonPkGenerator(connection, table(a, b), Set.of(b), new H2DbDriver());
            assertThrows(IllegalArgumentException.class,
                    () -> generator.generate(options(FeedOptions.PK_GENERATION_STRATEGY.AUTOINCREMENT)));
        }
    }
}

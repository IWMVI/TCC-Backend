package br.edu.fateczl.tcc.domain;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class DatabaseMigrationTest {

    private static final String[] DOMAIN_TABLES = {
            "cliente", "medida", "medida_feminina", "medida_masculina", "traje",
            "aluguel", "item_aluguel", "devolucao", "conta_financeira",
            "auth_account", "auth_session", "password_reset_token"
    };

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    @Test
    void migrationsDeDominioEAutenticacaoEstaoAplicadas() {
        MigrationInfo[] appliedMigrations = flyway.info().applied();

        assertEquals(2, appliedMigrations.length);
        assertEquals("1", appliedMigrations[0].getVersion().getVersion());
        assertEquals("2", appliedMigrations[1].getVersion().getVersion());
    }

    @Test
    void executarMigrationNovamenteNaoDuplicaHistorico() {
        Flyway restartedFlyway = Flyway.configure()
                .dataSource(dataSource)
                .load();

        restartedFlyway.migrate();

        assertEquals(2, restartedFlyway.info().applied().length);
    }

    @Test
    void migrationCriaTabelasEChavesEstrangeiras() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            for (String table : DOMAIN_TABLES) {
                assertTrue(tableExists(metadata, table), "Esperava encontrar a tabela " + table);
            }

            assertForeignKey(metadata, "medida", "cliente");
            assertForeignKey(metadata, "medida_feminina", "medida");
            assertForeignKey(metadata, "medida_masculina", "medida");
            assertForeignKey(metadata, "aluguel", "cliente");
            assertForeignKey(metadata, "item_aluguel", "aluguel");
            assertForeignKey(metadata, "item_aluguel", "traje");
            assertForeignKey(metadata, "devolucao", "aluguel");
            assertForeignKey(metadata, "conta_financeira", "cliente");
            assertForeignKey(metadata, "conta_financeira", "aluguel");
            assertForeignKey(metadata, "auth_session", "auth_account");
            assertForeignKey(metadata, "password_reset_token", "auth_account");
        }
    }

    private boolean tableExists(DatabaseMetaData metadata, String table) throws Exception {
        try (ResultSet tables = metadata.getTables(null, null, table.toUpperCase(Locale.ROOT), new String[]{"TABLE"})) {
            return tables.next();
        }
    }

    private void assertForeignKey(DatabaseMetaData metadata, String table, String referencedTable) throws Exception {
        try (ResultSet foreignKeys = metadata.getImportedKeys(null, null, table.toUpperCase(Locale.ROOT))) {
            while (foreignKeys.next()) {
                if (referencedTable.equalsIgnoreCase(foreignKeys.getString("PKTABLE_NAME"))) {
                    return;
                }
            }
        }

        assertTrue(false, "Esperava uma chave estrangeira de " + table + " para " + referencedTable);
    }
}
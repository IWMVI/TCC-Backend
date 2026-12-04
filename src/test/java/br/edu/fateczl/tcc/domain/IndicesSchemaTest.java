package br.edu.fateczl.tcc.domain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class IndicesSchemaTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void trajeTemIndiceDeStatus() throws Exception {
        assertIndiceExiste("traje", "idx_traje_status");
    }

    @Test
    void aluguelTemIndiceDeStatus() throws Exception {
        assertIndiceExiste("aluguel", "idx_aluguel_status");
    }

    @Test
    void aluguelTemIndiceCompostoDeStatusEDataDevolucao() throws Exception {
        assertIndiceExiste("aluguel", "idx_aluguel_status_data_devolucao");
    }

    @Test
    void financeiroTemIndiceDeTipoEDataVencimento() throws Exception {
        assertIndiceExiste("conta_financeira", "idx_financeiro_tipo_data_vencimento");
    }

    @Test
    void financeiroTemIndiceCompostoDeTipoDataLiquidacaoEDataVencimento() throws Exception {
        assertIndiceExiste("conta_financeira", "idx_financeiro_tipo_data_liquidacao_vencimento");
    }

    private void assertIndiceExiste(String tabela, String indice) throws Exception {
        // H2 armazena identificadores não citados em maiúsculas; getIndexInfo é case-sensitive.
        try (Connection conn = dataSource.getConnection();
             ResultSet rs = conn.getMetaData().getIndexInfo(null, null, tabela.toUpperCase(), false, false)) {
            boolean encontrado = false;
            while (rs.next()) {
                if (indice.equalsIgnoreCase(rs.getString("INDEX_NAME"))) {
                    encontrado = true;
                }
            }
            assertTrue(encontrado, "Esperava encontrar o índice " + indice + " na tabela " + tabela);
        }
    }
}

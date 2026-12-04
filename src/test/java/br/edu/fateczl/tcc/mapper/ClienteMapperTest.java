package br.edu.fateczl.tcc.mapper;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.edu.fateczl.tcc.domain.cliente.Cliente;
import br.edu.fateczl.tcc.domain.endereco.Endereco;
import br.edu.fateczl.tcc.domain.factory.ClienteFactory;
import br.edu.fateczl.tcc.dto.cliente.ClienteRequest;
import br.edu.fateczl.tcc.dto.cliente.ClienteResponse;
import br.edu.fateczl.tcc.dto.endereco.EnderecoRequest;
import br.edu.fateczl.tcc.enums.comum.SexoEnum;
import br.edu.fateczl.tcc.enums.endereco.SiglaEstados;

@DisplayName("Testes do ClienteMapper")
class ClienteMapperTest {

    @Nested
    @DisplayName("toEntity")
    class ToEntityTest {
        
        @Test
        void deve_converterParaEntidade_quando_requestValido() {
            EnderecoRequest enderecoRequest = new EnderecoRequest("01001000", "Rua Teste", "100", "São Paulo", "Centro", SiglaEstados.SP, "Sala 1");
            ClienteRequest request = new ClienteRequest("João", "12345678901", "joao@email.com", "11999999999", enderecoRequest, "MASCULINO");

            Cliente entity = ClienteMapper.toEntity(request);

            assertEquals("João", entity.getNome());
            assertEquals("12345678901", entity.getCpfCnpj());
            assertEquals("joao@email.com", entity.getEmail());
            assertEquals("11999999999", entity.getCelular());
            assertNotNull(entity.getEndereco());
            assertEquals("01001000", entity.getEndereco().getCep());
            assertEquals(SiglaEstados.SP, entity.getEndereco().getEstado());
        }

        @Test
        void deve_lancarExcecao_quando_enderecoNulo() {
            ClienteRequest request = new ClienteRequest("João", "12345678901", "joao@email.com", "11999999999", null, "MASCULINO");
            
            assertThrows(NullPointerException.class, () -> ClienteMapper.toEntity(request));
        }

        @Test
        void deve_definir_sexo_neutro_quando_sexo_for_nulo() {
            EnderecoRequest enderecoRequest = new EnderecoRequest("01001000", "Rua Teste", "100", "São Paulo", "Centro", SiglaEstados.SP, "Sala 1");
            ClienteRequest request = new ClienteRequest("Empresa XPTO LTDA", "12345678000195", "empresa@email.com", "11988888888", enderecoRequest, null);

            Cliente entity = ClienteMapper.toEntity(request);

            assertEquals(SexoEnum.NEUTRO, entity.getSexo());
        }

        @Test
        void deve_definir_sexo_neutro_quando_sexo_for_vazio() {
            EnderecoRequest enderecoRequest = new EnderecoRequest("01001000", "Rua Teste", "100", "São Paulo", "Centro", SiglaEstados.SP, "Sala 1");
            ClienteRequest request = new ClienteRequest("Empresa XPTO LTDA", "12345678000195", "empresa@email.com", "11988888888", enderecoRequest, "");

            Cliente entity = ClienteMapper.toEntity(request);

            assertEquals(SexoEnum.NEUTRO, entity.getSexo());
        }

        @Test
        void deve_definir_sexo_neutro_quando_sexo_for_espacos() {
            EnderecoRequest enderecoRequest = new EnderecoRequest("01001000", "Rua Teste", "100", "São Paulo", "Centro", SiglaEstados.SP, "Sala 1");
            ClienteRequest request = new ClienteRequest("Empresa XPTO LTDA", "12345678000195", "empresa@email.com", "11988888888", enderecoRequest, "   ");

            Cliente entity = ClienteMapper.toEntity(request);

            assertEquals(SexoEnum.NEUTRO, entity.getSexo());
        }
    }

    @Nested
    @DisplayName("toResponse")
    class ToResponseTest {
        
        @Test
        void deve_converterParaResponse_quando_entidadeValida() {
            Endereco endereco = Endereco.builder()
                    .cep("01001000")
                    .logradouro("Rua Teste")
                    .numero("100")
                    .cidade("São Paulo")
                    .bairro("Centro")
                    .estado(SiglaEstados.SP)
                    .complemento("Sala 1")
                    .build();
            Cliente entity = ClienteFactory.criar()
                    .comId(1L)
                    .comNome("João")
                    .comCpfCnpj("12345678901")
                    .comEmail("joao@email.com")
                    .comCelular("11999999999")
                    .comEndereco(endereco)
                    .comDataCadastro(LocalDate.now())
                    .construir();

            ClienteResponse response = ClienteMapper.toResponse(entity);

            assertEquals(1L, response.id());
            assertEquals("João", response.nome());
            assertEquals("12345678901", response.cpfCnpj());
            assertEquals("joao@email.com", response.email());
            assertNotNull(response.endereco());
            assertEquals("01001000", response.endereco().getCep());
        }

        @Test
        void deve_converterParaResponse_quando_enderecoNulo() {
            Cliente entity = ClienteFactory.criar()
                    .comId(1L)
                    .comNome("João")
                    .comCpfCnpj("12345678901")
                    .comEmail("joao@email.com")
                    .comCelular("11999999999")
                    .comEndereco(null)
                    .construir();

            ClienteResponse response = ClienteMapper.toResponse(entity);

            assertNull(response.endereco());
        }
    }
}
package data.light.academy.test;

import data.light.academy.business.ClienteBusiness;
import data.light.academy.dto.ClienteDTO;
import data.light.academy.model.Cliente;
import data.light.academy.util.CSVUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Classe de teste para verificar o funcionamento do sistema MVC
 * Utiliza JUnit 5 e Mockito para testes unitários
 */
public class TestSistema {

    private ClienteBusiness clienteBusiness;
    private Cliente clienteTeste;

    @BeforeEach
    void setUp() {
        clienteBusiness = new ClienteBusiness();
        clienteTeste = new Cliente(
                "1",
                "João da Silva",
                "joao.teste@email.com",
                Cliente.gerarHashSenha("senha123"),
                "(11) 99999-9999"
        );
    }

    @Test
    @DisplayName("Deve criar e validar um modelo Cliente corretamente")
    void testModeloCliente() {
        // Arrange
        Cliente cliente = new Cliente(
                "2",
                "Pedro Santos",
                "pedro@email.com",
                Cliente.gerarHashSenha("minhasenha"),
                "(11) 66666-6666"
        );

        // Act & Assert
        assertTrue(cliente.isValido(), "Cliente deve ser válido");
        assertEquals("Pedro Santos", cliente.getNome());
        assertEquals("pedro@email.com", cliente.getEmail());
        assertTrue(cliente.verificarSenha("minhasenha"), "Senha deve ser verificada corretamente");
        assertFalse(cliente.verificarSenha("senhaerrada"), "Senha incorreta deve retornar false");
    }

    @Test
    @DisplayName("Deve converter Cliente para CSV e criar Cliente a partir de CSV")
    void testConversaoCSV() {
        // Arrange & Act
        String csv = clienteTeste.toCSV();
        Cliente clienteFromCSV = Cliente.fromCSV(csv);

        // Assert
        assertNotNull(csv, "CSV não deve ser nulo");
        assertNotNull(clienteFromCSV, "Cliente criado do CSV não deve ser nulo");
        assertEquals(clienteTeste.getNome(), clienteFromCSV.getNome());
        assertEquals(clienteTeste.getEmail(), clienteFromCSV.getEmail());
    }

    @Test
    @DisplayName("Deve criar e manipular ClienteDTO corretamente")
    void testClienteDTO() {
        // Arrange
        ClienteDTO dto = new ClienteDTO(
                "1",
                "Maria Silva",
                "maria@email.com",
                "(11) 88888-8888",
                LocalDate.now()
        );

        // Act
        dto.setTelefone("(11) 77777-7777");

        // Assert
        assertEquals("Maria Silva", dto.getNome());
        assertEquals("maria@email.com", dto.getEmail());
        assertEquals("(11) 77777-7777", dto.getTelefone());
        assertNotNull(dto.getDataCadastro());
    }

    @Test
    @DisplayName("Deve validar dados de entrada no cadastro")
    void testValidacaoCadastro() {
        // Arrange
        try (MockedStatic<CSVUtil> mockedCSVUtil = Mockito.mockStatic(CSVUtil.class)) {
            mockedCSVUtil.when(() -> CSVUtil.emailJaExiste(anyString())).thenReturn(false);
            mockedCSVUtil.when(() -> CSVUtil.salvarCliente(any(Cliente.class))).thenReturn(true);

            // Act & Assert - Dados válidos
            Cliente clienteValido = clienteBusiness.cadastrarCliente(
                    "Nome Completo",
                    "email@valido.com",
                    "senha123",
                    "(11) 99999-9999"
            );
            assertNotNull(clienteValido, "Cliente válido deve ser cadastrado");

            // Act & Assert - Nome inválido
            Cliente clienteNomeInvalido = clienteBusiness.cadastrarCliente(
                    "",
                    "email@valido.com",
                    "senha123",
                    "(11) 99999-9999"
            );
            assertNull(clienteNomeInvalido, "Cliente com nome vazio não deve ser cadastrado");

            // Act & Assert - Email inválido
            Cliente clienteEmailInvalido = clienteBusiness.cadastrarCliente(
                    "Nome Completo",
                    "emailinvalido",
                    "senha123",
                    "(11) 99999-9999"
            );
            assertNull(clienteEmailInvalido, "Cliente com email inválido não deve ser cadastrado");

            // Act & Assert - Senha muito curta
            Cliente clienteSenhaCurta = clienteBusiness.cadastrarCliente(
                    "Nome Completo",
                    "email@valido.com",
                    "123",
                    "(11) 99999-9999"
            );
            assertNull(clienteSenhaCurta, "Cliente com senha curta não deve ser cadastrado");
        }
    }

    @Test
    @DisplayName("Deve fazer login com credenciais válidas")
    void testLoginValido() {
        // Arrange
        try (MockedStatic<CSVUtil> mockedCSVUtil = Mockito.mockStatic(CSVUtil.class)) {
            mockedCSVUtil.when(() -> CSVUtil.buscarClientePorEmail("joao.teste@email.com"))
                    .thenReturn(clienteTeste);

            // Act
            Cliente clienteLogado = clienteBusiness.fazerLogin("joao.teste@email.com", "senha123");

            // Assert
            assertNotNull(clienteLogado, "Login deve ser bem-sucedido");
            assertEquals("João da Silva", clienteLogado.getNome());
        }
    }

    @Test
    @DisplayName("Deve falhar login com credenciais inválidas")
    void testLoginInvalido() {
        // Arrange
        try (MockedStatic<CSVUtil> mockedCSVUtil = Mockito.mockStatic(CSVUtil.class)) {
            mockedCSVUtil.when(() -> CSVUtil.buscarClientePorEmail("joao.teste@email.com"))
                    .thenReturn(clienteTeste);

            // Act & Assert - Senha incorreta
            Cliente loginSenhaErrada = clienteBusiness.fazerLogin("joao.teste@email.com", "senhaerrada");
            assertNull(loginSenhaErrada, "Login com senha incorreta deve falhar");

            // Arrange - Email não existe
            mockedCSVUtil.when(() -> CSVUtil.buscarClientePorEmail("inexistente@email.com"))
                    .thenReturn(null);

            // Act & Assert - Email inexistente
            Cliente loginEmailInexistente = clienteBusiness.fazerLogin("inexistente@email.com", "senha123");
            assertNull(loginEmailInexistente, "Login com email inexistente deve falhar");
        }
    }

    @Test
    @DisplayName("Deve verificar se email já existe no sistema")
    void testEmailJaExiste() {
        // Arrange
        try (MockedStatic<CSVUtil> mockedCSVUtil = Mockito.mockStatic(CSVUtil.class)) {
            mockedCSVUtil.when(() -> CSVUtil.emailJaExiste("joao.teste@email.com")).thenReturn(true);
            mockedCSVUtil.when(() -> CSVUtil.emailJaExiste("novoemail@email.com")).thenReturn(false);

            // Act & Assert
            assertTrue(clienteBusiness.existe("joao.teste@email.com"), "Email existente deve retornar true");
            assertFalse(clienteBusiness.existe("novoemail@email.com"), "Email novo deve retornar false");
        }
    }

    @Test
    @DisplayName("Deve impedir cadastro com email já existente")
    void testCadastroEmailDuplicado() {
        // Arrange
        try (MockedStatic<CSVUtil> mockedCSVUtil = Mockito.mockStatic(CSVUtil.class)) {
            mockedCSVUtil.when(() -> CSVUtil.emailJaExiste("joao.teste@email.com")).thenReturn(true);

            // Act
            Cliente clienteDuplicado = clienteBusiness.cadastrarCliente(
                    "Outro Nome",
                    "joao.teste@email.com",
                    "senha123",
                    "(11) 88888-8888"
            );

            // Assert
            assertNull(clienteDuplicado, "Não deve permitir cadastro com email duplicado");
        }
    }

    @Test
    @DisplayName("Deve gerar hash de senha consistente")
    void testHashSenha() {
        // Arrange
        String senha = "minhasenha123";

        // Act
        String hash1 = Cliente.gerarHashSenha(senha);
        String hash2 = Cliente.gerarHashSenha(senha);

        // Assert
        assertNotNull(hash1, "Hash não deve ser nulo");
        assertEquals(hash1, hash2, "Hashes da mesma senha devem ser iguais");
        assertNotEquals(senha, hash1, "Hash deve ser diferente da senha original");
    }

    @Test
    @DisplayName("Deve validar Cliente com dados obrigatórios")
    void testValidacaoCliente() {
        // Arrange & Act & Assert - Cliente válido
        Cliente clienteValido = new Cliente("1", "Nome", "email@test.com", "hash", "123456789");
        assertTrue(clienteValido.isValido(), "Cliente com todos os dados deve ser válido");

        // Cliente com nome vazio
        Cliente clienteNomeVazio = new Cliente("1", "", "email@test.com", "hash", "123456789");
        assertFalse(clienteNomeVazio.isValido(), "Cliente com nome vazio deve ser inválido");

        // Cliente com email sem @
        Cliente clienteEmailInvalido = new Cliente("1", "Nome", "emailinvalido", "hash", "123456789");
        assertFalse(clienteEmailInvalido.isValido(), "Cliente com email sem @ deve ser inválido");

        // Cliente com telefone vazio
        Cliente clienteTelefoneVazio = new Cliente("1", "Nome", "email@test.com", "hash", "");
        assertFalse(clienteTelefoneVazio.isValido(), "Cliente com telefone vazio deve ser inválido");
    }
}
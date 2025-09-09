package data.light.academy.util;

import data.light.academy.model.Cliente;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitário para manipulação de arquivos CSV - Persistência de Dados
 */
public class CSVUtil {
    private static final String ARQUIVO_CLIENTES = "data/clientes.csv";
    private static final String CABECALHO_CSV = "id,nome,email,senhaHash,telefone,dataCadastro";

    /**
     * Cria o arquivo CSV caso não exista
     */
    public static void inicializarArquivo() {
        try {
            Path diretorio = Paths.get("data");
            if (!Files.exists(diretorio)) {
                Files.createDirectories(diretorio);
                System.out.println("Diretório 'data' criado.");
            }

            Path arquivo = Paths.get(ARQUIVO_CLIENTES);
            if (!Files.exists(arquivo)) {
                Files.write(arquivo, (CABECALHO_CSV + System.lineSeparator()).getBytes(),
                        StandardOpenOption.CREATE);
                System.out.println("Arquivo 'clientes.csv' criado com sucesso.");
            }
        } catch (IOException e) {
            System.err.println("Erro ao inicializar arquivo CSV: " + e.getMessage());
        }
    }

    /**
     * Lê todos os clientes do arquivo CSV
     * @return Lista de clientes
     */
    public static List<Cliente> lerTodosClientes() {
        List<Cliente> clientes = new ArrayList<>();

        try {
            Path arquivo = Paths.get(ARQUIVO_CLIENTES);
            if (!Files.exists(arquivo)) {
                inicializarArquivo();
                return clientes;
            }

            List<String> linhas = Files.readAllLines(arquivo);

            // Pula a primeira linha (cabeçalho)
            for (int i = 1; i < linhas.size(); i++) {
                String linha = linhas.get(i).trim();
                if (!linha.isEmpty()) {
                    Cliente cliente = Cliente.fromCSV(linha);
                    if (cliente != null && cliente.isValido()) {
                        clientes.add(cliente);
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Erro ao ler arquivo CSV: " + e.getMessage());
        }

        return clientes;
    }

    /**
     * Busca um cliente por email
     * @param email Email do cliente
     * @return Cliente encontrado ou null
     */
    public static Cliente buscarClientePorEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        List<Cliente> clientes = lerTodosClientes();

        for (Cliente cliente : clientes) {
            if (cliente.getEmail().equalsIgnoreCase(email.trim())) {
                return cliente;
            }
        }

        return null;
    }

    /**
     * Verifica se um email já está cadastrado
     * @param email Email a verificar
     * @return true se já existe, false caso contrário
     */
    public static boolean emailJaExiste(String email) {
        return buscarClientePorEmail(email) != null;
    }

    /**
     * Salva um novo cliente no arquivo CSV
     * @param cliente Cliente a ser salvo
     * @return true se salvou com sucesso, false caso contrário
     */
    public static boolean salvarCliente(Cliente cliente) {
        if (cliente == null || !cliente.isValido()) {
            System.err.println("Cliente inválido para salvar.");
            return false;
        }

        try {
            inicializarArquivo();

            // Verifica se email já existe
            if (emailJaExiste(cliente.getEmail())) {
                System.err.println("Email já cadastrado: " + cliente.getEmail());
                return false;
            }

            // Gera ID único
            String novoId = gerarProximoId();
            cliente.setId(novoId);

            // Adiciona ao arquivo
            Path arquivo = Paths.get(ARQUIVO_CLIENTES);
            String linhaCSV = cliente.toCSV() + System.lineSeparator();

            Files.write(arquivo, linhaCSV.getBytes(), StandardOpenOption.APPEND);

            System.out.println("Cliente salvo com sucesso! ID: " + novoId);
            return true;

        } catch (IOException e) {
            System.err.println("Erro ao salvar cliente: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gera o próximo ID disponível
     * @return Próximo ID como String
     */
    private static String gerarProximoId() {
        List<Cliente> clientes = lerTodosClientes();
        int maiorId = 0;

        for (Cliente cliente : clientes) {
            try {
                int id = Integer.parseInt(cliente.getId());
                if (id > maiorId) {
                    maiorId = id;
                }
            } catch (NumberFormatException e) {
                // Ignora IDs que não são números
            }
        }

        return String.valueOf(maiorId + 1);
    }
}
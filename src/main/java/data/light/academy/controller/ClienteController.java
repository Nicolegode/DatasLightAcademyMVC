package data.light.academy.controller;

import data.light.academy.business.ClienteBusiness;
import data.light.academy.model.Cliente;
import data.light.academy.util.CSVUtil;

/**
 * Controlador responsável pelas operações de interface com o usuário para clientes
 */
public class ClienteController extends Controller<Cliente, ClienteBusiness> {

    private Cliente clienteLogado = null;

    /**
     * Construtor do controlador de cliente
     */
    public ClienteController() {
        super(new ClienteBusiness());
    }

    /**
     * Inicializa o sistema
     */
    public void inicializarSistema() {
        System.out.println("==============================================");
        System.out.println("    DATA'S LIGHT ACADEMY - SISTEMA LOGIN     ");
        System.out.println("==============================================");
        System.out.println();

        // Inicializa o sistema
        CSVUtil.inicializarArquivo();

        boolean sistemaAtivo = true;

        while (sistemaAtivo) {
            try {
                sistemaAtivo = exibirMenu();
            } catch (Exception e) {
                System.err.println("Erro inesperado: " + e.getMessage());
                System.out.println("Pressione ENTER para continuar...");
                scanner.nextLine();
            }
        }

        System.out.println("\nObrigado por usar o sistema Data's Light Academy!");
        System.out.println("Sistema encerrado.");
        scanner.close();
    }

    /**
     * Exibe o menu apropriado baseado no estado do cliente
     * @return true para continuar, false para sair
     */
    @Override
    public boolean exibirMenu() {
        if (clienteLogado == null) {
            return exibirMenuPrincipal();
        } else {
            return exibirMenuLogado();
        }
    }

    /**
     * Exibe o menu principal (quando não há cliente logado)
     * @return false se usuário escolher sair, true caso contrário
     */
    private boolean exibirMenuPrincipal() {
        System.out.println("\n=============== MENU PRINCIPAL ===============");
        System.out.println("1. Fazer Login");
        System.out.println("2. Cadastrar Novo Cliente");
        System.out.println("0. Sair do Sistema");
        System.out.println("=============================================");
        System.out.print("Escolha uma opção: ");

        try {
            String opcao = scanner.nextLine().trim();
            return processarOpcao(opcao);

        } catch (Exception e) {
            System.err.println("Erro ao processar opção: " + e.getMessage());
            return true;
        }
    }

    /**
     * Exibe o menu para cliente logado
     * @return false se usuário escolher sair, true caso contrário
     */
    private boolean exibirMenuLogado() {
        System.out.println("\n==============================================");
        System.out.println("       Bem-vindo ao Data's Light Academy!     ");
        System.out.println("==============================================");
        System.out.println("Cliente: " + clienteLogado.getNome());
        System.out.println("==============================================");
        System.out.println("0. Sair do Sistema");
        System.out.println("==============================================");
        System.out.print("Escolha uma opção: ");

        try {
            String opcao = scanner.nextLine().trim();

            if (opcao.equals("0")) {
                if (clienteLogado != null) {
                    business.fazerLogout(clienteLogado);
                }
                return false;
            } else {
                System.err.println("Opção inválida! Tente novamente.");
            }

        } catch (Exception e) {
            System.err.println("Erro ao processar opção: " + e.getMessage());
        }

        return true;
    }

    /**
     * Processa a opção selecionada pelo usuário
     * @param opcao Opção selecionada
     * @return true para continuar, false para sair
     */
    @Override
    public boolean processarOpcao(String opcao) {
        switch (opcao) {
            case "1":
                realizarLogin();
                break;
            case "2":
                realizarCadastro();
                break;
            case "0":
                return false;
            default:
                System.err.println("Opção inválida! Tente novamente.");
        }
        return true;
    }

    /**
     * Realiza o processo de login
     */
    private void realizarLogin() {
        System.out.println("\n=== REALIZANDO LOGIN ===");

        Cliente cliente = business.fazerLoginInterativo(scanner);

        if (cliente != null) {
            clienteLogado = cliente;
            System.out.println("Redirecionando para área do cliente...");
        } else {
            System.out.println("Falha no login. Tente novamente.");
        }

        pausar();
    }

    /**
     * Realiza o processo de cadastro
     */
    private void realizarCadastro() {
        System.out.println("\n=== CADASTRANDO UM NOVO CLIENTE ===");

        Cliente cliente = business.cadastrarClienteInterativo(scanner);

        if (cliente != null) {
            System.out.println("Deseja fazer login agora? (s/n): ");
            String resposta = scanner.nextLine().trim().toLowerCase();

            if (resposta.equals("s") || resposta.equals("sim")) {
                clienteLogado = cliente;
                System.out.println("Login automático realizado!");
                System.out.println("Redirecionando para área do cliente...");
            }
        } else {
            System.out.println("Falha no cadastro. Tente novamente.");
        }

        pausar();
    }

    /**
     * Pausa a execução até o usuário pressionar ENTER
     */
    private void pausar() {
        System.out.println("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }
}
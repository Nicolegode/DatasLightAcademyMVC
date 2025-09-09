package data.light.academy;

import data.light.academy.controller.ClienteController;

/**
 * Classe principal do Sistema Data's Light Academy
 * Sistema de Login e Gerenciamento de Clientes seguindo padrão MVC
 */
public class Main {

    public static void main(String[] args) {
        // Cria o controlador principal e inicia o sistema
        ClienteController clienteController = new ClienteController();
        clienteController.inicializarSistema();
    }
}
package data.light.academy.controller;

import data.light.academy.business.Business;
import data.light.academy.model.Model;
import java.util.Scanner;

/**
 * Classe base para todos os controladores
 * @param <T> Tipo do modelo que será controlado
 * @param <B> Tipo da classe de negócio associada
 */
public abstract class Controller<T extends Model<T>, B extends Business<T>> {

    protected B business;
    protected Scanner scanner;

    /**
     * Construtor que recebe a instância da classe de negócio
     * @param business Instância da classe de negócio
     */
    public Controller(B business) {
        this.business = business;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Exibe o menu principal do controlador
     * @return true para continuar, false para sair
     */
    public abstract boolean exibirMenu();

    /**
     * Processa a opção selecionada pelo usuário
     * @param opcao Opção selecionada
     * @return true para continuar, false para sair
     */
    public abstract boolean processarOpcao(String opcao);
}
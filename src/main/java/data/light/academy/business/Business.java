package data.light.academy.business;

import data.light.academy.model.Model;

/**
 * Classe base para todas as classes de negócio
 * @param <T> Tipo do modelo que será manipulado
 */
public abstract class Business<T extends Model<T>> {

    /**
     * Salva uma entidade
     * @param entity Entidade a ser salva
     * @return true se salvou com sucesso, false caso contrário
     */
    public abstract boolean salvar(T entity);

    /**
     * Busca uma entidade por identificador
     * @param identificador Identificador da entidade
     * @return Entidade encontrada ou null
     */
    public abstract T buscar(String identificador);

    /**
     * Verifica se uma entidade já existe
     * @param identificador Identificador da entidade
     * @return true se existe, false caso contrário
     */
    public abstract boolean existe(String identificador);
}
package data.light.academy.model;

/**
 * Classe base abstrata para todos os modelos do sistema
 * @param <T> Tipo do modelo
 */
public abstract class Model<T> {

    /**
     * Valida se os dados do modelo estão corretos
     * @return true se válido, false caso contrário
     */
    public abstract boolean isValido();

    /**
     * Converte o modelo para formato CSV
     * @return String no formato CSV
     */
    public abstract String toCSV();
}
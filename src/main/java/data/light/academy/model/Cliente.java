package data.light.academy.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Classe modelo para representar um Cliente no sistema
 */
public class Cliente extends Model<Cliente> {
    private String id;
    private String nome;
    private String email;
    private String senhaHash;
    private String telefone;
    private LocalDate dataCadastro;

    // Construtor padrão
    public Cliente() {
        this.dataCadastro = LocalDate.now();
    }

    // Construtor completo
    public Cliente(String id, String nome, String email, String senhaHash, String telefone) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.telefone = telefone;
        this.dataCadastro = LocalDate.now();
    }

    // Construtor para leitura do CSV
    public Cliente(String id, String nome, String email, String senhaHash, String telefone, LocalDate dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.telefone = telefone;
        this.dataCadastro = dataCadastro;
    }

    /**
     * Converte o cliente para formato CSV
     * @return String no formato CSV
     */
    @Override
    public String toCSV() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return String.join(",",
                id != null ? id : "",
                nome != null ? nome : "",
                email != null ? email : "",
                senhaHash != null ? senhaHash : "",
                telefone != null ? telefone : "",
                dataCadastro != null ? dataCadastro.format(formatter) : ""
        );
    }

    /**
     * Cria um cliente a partir de uma linha CSV
     * @param csvLine linha do CSV
     * @return Cliente criado
     */
    public static Cliente fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) {
            return null;
        }

        String[] dados = csvLine.split(",");
        if (dados.length < 6) {
            return null;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate data = LocalDate.parse(dados[5], formatter);

            return new Cliente(
                    dados[0].trim(),
                    dados[1].trim(),
                    dados[2].trim(),
                    dados[3].trim(),
                    dados[4].trim(),
                    data
            );
        } catch (Exception e) {
            System.err.println("Erro ao converter linha CSV: " + csvLine);
            return null;
        }
    }

    /**
     * Gera hash simples da senha (apenas para demonstração)
     */
    public static String gerarHashSenha(String senha) {
        if (senha == null) return "";
        return String.valueOf(senha.hashCode());
    }

    /**
     * Verifica se a senha fornecida corresponde ao hash armazenado
     */
    public boolean verificarSenha(String senha) {
        if (senha == null || this.senhaHash == null) {
            return false;
        }
        return this.senhaHash.equals(gerarHashSenha(senha));
    }

    /**
     * Valida se os dados do cliente estão corretos
     */
    @Override
    public boolean isValido() {
        return nome != null && !nome.trim().isEmpty() &&
                email != null && !email.trim().isEmpty() && email.contains("@") &&
                senhaHash != null && !senhaHash.trim().isEmpty() &&
                telefone != null && !telefone.trim().isEmpty();
    }

    // Getters e Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cliente cliente = (Cliente) obj;
        return Objects.equals(email, cliente.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return "Cliente{" +
                "id='" + id + '\'' +
                ", nome='" + nome + '\'' +
                ", email='" + email + '\'' +
                ", telefone='" + telefone + '\'' +
                ", dataCadastro=" + (dataCadastro != null ? dataCadastro.format(formatter) : "N/A") +
                '}';
    }
}
package br.com.lavacao.model;

public record Cliente(Long id, String nome, String telefone, String email) {
    public Cliente(String nome, String telefone, String email) {
        this(null, nome, telefone, email);
    }

    public Cliente {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Identificador de cliente inválido.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do cliente.");
        }
        nome = nome.strip();
        telefone = telefone == null ? "" : telefone.strip();
        email = email == null ? "" : email.strip();
    }
}

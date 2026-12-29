package br.com.rayza.banco.entities;

public class Cliente {
    private final String nome;

    public Cliente(String nome) {
        if (!nome.matches("[\\p{L}][\\p{L} .'-]{1,39}"))
            throw new IllegalArgumentException("Use um nome fictício de 2 a 40 caracteres.");
        this.nome = nome;
    }

    public String getNome() { return nome; }
}

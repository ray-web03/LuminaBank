package br.com.rayza.banco.entities;

import java.math.BigDecimal;

public class ContaPoupanca extends Conta {
    public static final BigDecimal LIMITE_PIX = new BigDecimal("500.00");

    public ContaPoupanca(int numero, Cliente titular, String chave) {
        this(numero, titular, chave, null);
    }

    public ContaPoupanca(int numero, Cliente titular, String chave, Historico historico) {
        super(numero, titular, chave, historico);
    }

    @Override
    public String getTipo() { return "Poupança"; }

    // Regra fictícia deste simulador.
    @Override
    public BigDecimal limitePix() { return LIMITE_PIX; }
}

package br.com.rayza.banco.entities;

import java.math.BigDecimal;

public class ContaPoupanca extends Conta {
    public ContaPoupanca(int numero, Cliente titular, String chave) {
        super(numero, titular, chave);
    }

    @Override
    public String getTipo() { return "Poupança"; }

    // Regra fictícia deste simulador.
    @Override
    public BigDecimal limitePix() { return new BigDecimal("500.00"); }
}

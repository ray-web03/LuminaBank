package br.com.rayza.banco.entities;

import java.math.BigDecimal;

public class ContaCorrente extends Conta {
    public ContaCorrente(int numero, Cliente titular, String chave) {
        super(numero, titular, chave);
    }

    @Override
    public String getTipo() { return "Corrente"; }

    // Regra fictícia deste simulador.
    @Override
    public BigDecimal limitePix() { return new BigDecimal("2000.00"); }
}

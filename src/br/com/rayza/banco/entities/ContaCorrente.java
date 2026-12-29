package br.com.rayza.banco.entities;

import java.math.BigDecimal;

public class ContaCorrente extends Conta {
    public static final BigDecimal LIMITE_PIX = new BigDecimal("2000.00");

    public ContaCorrente(int numero, Cliente titular, String chave) {
        this(numero, titular, chave, null);
    }

    public ContaCorrente(int numero, Cliente titular, String chave, Historico historico) {
        super(numero, titular, chave, historico);
    }

    @Override
    public String getTipo() { return "Corrente"; }

    // Regra fictícia deste simulador.
    @Override
    public BigDecimal limitePix() { return LIMITE_PIX; }
}

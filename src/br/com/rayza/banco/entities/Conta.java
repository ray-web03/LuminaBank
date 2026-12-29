package br.com.rayza.banco.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Conta {
    private final int numero;
    private final Cliente titular;
    private final String chave;
    private BigDecimal saldo = new BigDecimal("0.00");
    private final List<Movimentacao> extrato = new ArrayList<>();

    protected Conta(int numero, Cliente titular, String chave) {
        this.numero = numero;
        this.titular = titular;
        this.chave = chave;
    }

    public int getNumero() { return numero; }
    public String getNome() { return titular.getNome(); }
    public String getChave() { return chave; }
    public BigDecimal getSaldo() { return saldo; }
    public List<Movimentacao> getExtrato() { return List.copyOf(extrato); }
    public abstract String getTipo();
    public abstract BigDecimal limitePix();

    private void validarValor(BigDecimal valor) {
        if (valor.signum() <= 0 || valor.scale() > 2)
            throw new IllegalArgumentException("Informe um valor positivo com até duas casas decimais.");
    }

    private void validarSaida(BigDecimal valor) {
        validarValor(valor);
        if (valor.compareTo(saldo) > 0)
            throw new IllegalArgumentException("Saldo insuficiente.");
    }

    private void registrar(LocalDateTime data, String descricao, BigDecimal valor) {
        saldo = saldo.add(valor);
        extrato.add(new Movimentacao(data, descricao, valor, saldo));
    }

    public void depositar(BigDecimal valor, LocalDateTime data) {
        validarValor(valor);
        registrar(data, "Depósito", valor);
    }

    public void sacar(BigDecimal valor, LocalDateTime data) {
        validarSaida(valor);
        registrar(data, "Saque", valor.negate());
    }

    public void enviarPix(Conta destino, BigDecimal valor, LocalDateTime data) {
        // Valide tudo antes de lançar o débito e o crédito.
        if (destino == null || destino == this)
            throw new IllegalArgumentException("Selecione outra conta válida.");
        validarSaida(valor);
        if (valor.compareTo(limitePix()) > 0)
            throw new IllegalArgumentException("Valor acima do limite por Pix desta conta.");
        registrar(data, "Pix para " + destino.getNome() + " #" + destino.numero, valor.negate());
        destino.registrar(data, "Pix de " + getNome() + " #" + numero, valor);
    }
}

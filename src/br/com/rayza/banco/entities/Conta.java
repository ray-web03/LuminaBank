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

    private final Historico historico;

    protected Conta(int numero, Cliente titular, String chave, Historico historico) {
        this.historico = historico;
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
        if (valor.signum() <= 0 || valor.scale() > 2 || valor.precision() - (long) valor.scale() > 9)
            throw new IllegalArgumentException("Informe um valor positivo com até 9 dígitos inteiros e duas casas decimais.");
    }

    private void validarSaida(BigDecimal valor) {
        validarValor(valor);
        if (valor.compareTo(saldo) > 0)
            throw new IllegalArgumentException("Saldo insuficiente.");
    }

    private void registrar(LocalDateTime data, String descricao, BigDecimal valor) {
        if (data == null) throw new IllegalArgumentException("Informe a data da operação.");
        valor = valor.setScale(2);
        saldo = saldo.add(valor);
        extrato.add(new Movimentacao(data, descricao, valor, saldo));
    }

    private void gravarEvento(String acao, String destino, BigDecimal valor, LocalDateTime data) {
        if (historico != null)
            historico.registrar(acao + "|" + chave + "|" + destino + "|" + valor.toPlainString() + "|" + data);
    }

    public void depositar(BigDecimal valor, LocalDateTime data) {
        validarValor(valor);
        registrar(data, "Depósito", valor);
        gravarEvento("DEPOSITO", "", valor, data);
    }

    public void sacar(BigDecimal valor, LocalDateTime data) {
        validarSaida(valor);
        registrar(data, "Saque", valor.negate());
        gravarEvento("SAQUE", "", valor, data);
    }

    public void enviarPix(Conta destino, BigDecimal valor, LocalDateTime data) {
        transferir(destino, valor, data, true);
    }

    void restaurarPix(Historico origem, Conta destino, BigDecimal valor, LocalDateTime data) {
        if (origem != historico) throw new IllegalArgumentException("Histórico de outro banco.");
        transferir(destino, valor, data, false);
    }

    public void validarPix(Conta destino, BigDecimal valor) {
        validarPix(destino, valor, true);
    }

    private void validarPix(Conta destino, BigDecimal valor, boolean aplicarLimite) {
        if (destino == null || destino == this || destino.historico != historico)
            throw new IllegalArgumentException("Selecione outra conta válida.");
        validarSaida(valor);
        if (aplicarLimite && valor.compareTo(limitePix()) > 0)
            throw new IllegalArgumentException("Valor acima do limite por Pix desta conta.");
    }

    private void transferir(Conta destino, BigDecimal valor, LocalDateTime data, boolean aplicarLimite) {
        validarPix(destino, valor, aplicarLimite);
        registrar(data, "Pix para " + destino.getNome() + " #" + destino.numero, valor.negate());
        destino.registrar(data, "Pix de " + getNome() + " #" + numero, valor);
        gravarEvento("PIX", destino.chave, valor, data);
    }
}

package br.com.rayza.banco.services;

import br.com.rayza.banco.entities.*;
import br.com.rayza.banco.utils.Dinheiro;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class Banco {
    private final List<Conta> contas = new ArrayList<>();
    private final List<String> eventos = new ArrayList<>();

    public List<String> getEventos() { return List.copyOf(eventos); }

    public Conta buscar(String chave) {
        for (Conta conta : contas) {
            if (conta.getChave().equalsIgnoreCase(chave.trim())) return conta;
        }
        throw new IllegalArgumentException("Chave fictícia não encontrada.");
    }

    // Busca uma conta pelo número
    public Conta buscarPorNumero(String numero) {

        for (Conta conta : contas) {

            if (String.valueOf(conta.getNumero()).equals(numero.trim())) {
                return conta;
            }

        }

        throw new IllegalArgumentException(
                "Número de conta não encontrado."
        );
    }

    public Conta entrar(String numero, String codigo) {
        // Código público de demonstração. Não use senhas pessoais.
        for (Conta conta : contas) {
            if (numero.equals(String.valueOf(conta.getNumero())) && codigo.equals("1234"))
                return conta;
        }
        throw new IllegalArgumentException("Confira o número da conta e o código de demonstração.");
    }

    public Conta cadastrar(String nome, String chave, String tipo) {
        String apelido = chave.trim().toLowerCase(Locale.ROOT);
        if (!apelido.matches("[a-z][a-z0-9]{2,19}"))
            throw new IllegalArgumentException("Use de 3 a 20 letras e números, começando por letra sem acento.");
        for (Conta conta : contas) {
            if (conta.getChave().equals(apelido))
                throw new IllegalArgumentException("Esta chave já está em uso.");
        }
        int numero = 1001 + contas.size();
        Cliente cliente = new Cliente(nome.trim());
        Conta nova = switch (tipo) {
            case "Corrente" -> new ContaCorrente(numero, cliente, apelido);
            case "Poupança" -> new ContaPoupanca(numero, cliente, apelido);
            default -> throw new IllegalArgumentException("Tipo de conta inválido.");
        };
        contas.add(nova);
        eventos.add("CONTA|" + cliente.getNome() + "|" + apelido + "|" + tipo);
        return nova;
    }

    // Um Pix gera dois lançamentos, mas apenas uma linha no arquivo.
    public void operar(String acao, String origem, String destino, String entrada, LocalDateTime data) {
        Conta conta = buscar(origem);
        BigDecimal valor = Dinheiro.ler(entrada);
        switch (acao) {
            case "DEPOSITO" -> conta.depositar(valor, data);
            case "SAQUE" -> conta.sacar(valor, data);
            case "PIX" -> conta.enviarPix(buscar(destino), valor, data);
            default -> throw new IllegalArgumentException("Operação desconhecida.");
        }
        String chaveDestino = acao.equals("PIX") ? destino.trim().toLowerCase(Locale.ROOT) : "";
        eventos.add(acao + "|" + conta.getChave() + "|" + chaveDestino + "|" + valor + "|" + data);
    }
}

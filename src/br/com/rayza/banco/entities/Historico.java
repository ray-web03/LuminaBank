package br.com.rayza.banco.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// As contas de um mesmo banco compartilham a ordem dos eventos.
public final class Historico {
    private final List<String> eventos = new ArrayList<>();

    public List<String> eventos() { return List.copyOf(eventos); }

    public void registrarCadastro(Conta conta) {
        eventos.add("CONTA|" + conta.getNome() + "|" + conta.getChave() + "|" + conta.getTipo());
    }

    // Somente o histórico compartilhado por estas contas pode restaurar o Pix.
    public void restaurarPix(Conta de, Conta para, BigDecimal valor, LocalDateTime data) {
        de.restaurarPix(this, para, valor, data);
    }

    void registrar(String evento) { eventos.add(evento); }
}

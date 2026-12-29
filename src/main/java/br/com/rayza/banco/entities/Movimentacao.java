package br.com.rayza.banco.entities;
import br.com.rayza.banco.utils.Dinheiro;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Um registro imutável. O saldo é o que existia logo após a operação.
public record Movimentacao(LocalDateTime data, String descricao,
                           BigDecimal valor, BigDecimal saldoApos) {
    @Override
    public String toString() {
        String horario = data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        String sinal = valor.signum() > 0 ? "+" : "-";
        return horario + " | " + descricao + " | " + sinal + Dinheiro.formatar(valor.abs())
                + " | Saldo: " + Dinheiro.formatar(saldoApos);
    }
}

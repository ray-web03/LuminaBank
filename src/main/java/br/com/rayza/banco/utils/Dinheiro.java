package br.com.rayza.banco.utils;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class Dinheiro {
    // Aceita 25, 25.5 ou 25,50. Não tenta adivinhar separadores de milhar.
    public static BigDecimal ler(String texto) {
        String valor = texto.trim();
        if (!valor.matches("[0-9]{1,9}([.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException("Digite até 9 dígitos e até 2 casas decimais. Exemplo: 25,50.");
        }
        return new BigDecimal(valor.replace(',', '.')).setScale(2);
    }

    public static String formatar(BigDecimal valor) {
        Locale brasil = Locale.forLanguageTag("pt-BR");
        return NumberFormat.getCurrencyInstance(brasil).format(valor);
    }
}

import br.com.rayza.banco.services.*;
import br.com.rayza.banco.entities.*;
import br.com.rayza.banco.utils.Dinheiro;
import java.nio.file.*;
import java.time.LocalDateTime;

public class BancoTeste {
    private static int total;
    static void conferir(boolean passou, String caso) {
        if (!passou) throw new AssertionError(caso);
        System.out.println(++total + " OK | " + caso);
    }

    static void recusar(Runnable tarefa, String caso) {
        try {
            tarefa.run();
            throw new AssertionError(caso);
        } catch (IllegalArgumentException esperado) {
            conferir(true, caso);
        }
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("teste-lumina");
        Path dados = pasta.resolve("teste.txt");
        Arquivo arquivo = new Arquivo(dados);
        Banco banco = arquivo.carregar();
        Conta a = banco.entrar("1001", "1234");
        Conta b = banco.buscar("THEO");
        LocalDateTime hoje = LocalDateTime.now();
        conferir(a.getNome().equals("Zoe") && b.getNumero() == 1002, "Contas iniciais");
        recusar(() -> banco.entrar("1001","1235"), "Código inválido");
        recusar(() -> banco.entrar("3000","1234"), "Conta inexistente");
        recusar(() -> banco.cadastrar("Theo","ZOE","Corrente"), "Chave duplicada");
        recusar(() -> banco.cadastrar("Luna","a|b","Corrente"), "Chave inválida");
        Conta c = banco.cadastrar("Luna","luna","Poupança");
        conferir(c.getNumero() == 1003 && c.getSaldo().signum() == 0, "Cadastro");
        int antes = banco.getEventos().size();
        recusar(() -> banco.operar("PIX","zoe","zoe","1",hoje), "Pix para si");
        recusar(() -> banco.operar("PIX","zoe","xyz","1",hoje), "Destino desconhecido");
        recusar(() -> banco.operar("SAQUE","zoe","","501",hoje), "Saldo insuficiente");
        recusar(() -> banco.operar("DEPOSITO","zoe","","0",hoje), "Zero");
        recusar(() -> banco.operar("PIX","zoe","theo","-5",hoje), "Negativo");
        recusar(() -> a.validarPix(b, Dinheiro.ler("0,00")), "Pix zero antes da confirmação");
        recusar(() -> banco.operar("PIX", "zoe", "theo", "0", hoje), "Pix zero na execução");
        recusar(() -> a.validarPix(b, Dinheiro.ler("501")), "Saldo antes da confirmação");
        a.validarPix(b, Dinheiro.ler("25,50"));
        conferir(a.getSaldo().equals(Dinheiro.ler("500")) && b.getExtrato().size() == 1,
                "Prévia válida sem movimentação");
        recusar(() -> Dinheiro.ler("1.005"), "Casas em excesso");
        recusar(() -> Dinheiro.ler("abc"), "Valor não numérico");
        conferir(antes == banco.getEventos().size() && a.getExtrato().size()==1, "Recusas sem lançamentos");
        banco.operar("PIX","zoe","theo","25,50",hoje);
        conferir(a.getSaldo().equals(Dinheiro.ler("474.50")) && b.getSaldo().equals(Dinheiro.ler("125,50")), "Pix com centavos");
        conferir(a.getExtrato().get(1).valor().negate().equals(b.getExtrato().get(1).valor()), "Lançamentos opostos");
        banco.operar("DEPOSITO","theo","","600",hoje);
        recusar(() -> banco.operar("PIX","theo","zoe","501",hoje), "Limite da poupança");
        banco.operar("DEPOSITO","zoe","","3000",hoje);
        recusar(() -> banco.operar("PIX","zoe","theo","2001",hoje), "Limite da corrente");
        banco.operar("PIX","zoe","luna","2000",hoje);
        banco.operar("SAQUE","luna","","2000",hoje);
        conferir(c.getSaldo().signum()==0,"Pix no limite e saque total");
        Conta destinatario = banco.buscarPorNumero(" 1002 ");
        conferir(destinatario == b, "Busca pelo número com espaços");
        recusar(() -> banco.buscarPorNumero("9999"), "Número inexistente");
        recusar(() -> banco.buscarPorNumero(""), "Número vazio");
        banco.operar("PIX", a.getChave(), destinatario.getChave(), "0,01", hoje);
        conferir(a.getSaldo().equals(Dinheiro.ler("1474,49")) && b.getSaldo().equals(Dinheiro.ler("725,51")),
                "Pix de um centavo por número da conta");

        int eventosAntes = banco.getEventos().size();
        a.depositar(Dinheiro.ler("10"), hoje);
        a.sacar(Dinheiro.ler("2"), hoje);
        a.enviarPix(b, Dinheiro.ler("3"), hoje);
        conferir(banco.getEventos().size() == eventosAntes + 3, "Um evento por operação direta");
        recusar(() -> a.depositar(new java.math.BigDecimal("1000000000"), hoje), "Depósito fora do formato do arquivo");
        recusar(() -> a.sacar(Dinheiro.ler("1"), null), "Data ausente");
        arquivo.salvar(banco);
        Banco reaberto = arquivo.carregar();
        for (Conta conta : new Conta[]{a,b,c}) {
            Conta copia = reaberto.buscar(conta.getChave());
            conferir(copia.getSaldo().equals(conta.getSaldo()) && copia.getExtrato().equals(conta.getExtrato()),
                    "Recuperação de " + conta.getNome());
        }
        // Simula um Pix autorizado quando o limite da poupança era maior.
        Files.writeString(dados, "CONTA|Zoe|zoe|Corrente\nCONTA|Theo|theo|Poupança\n"
                + "DEPOSITO|theo||1200|" + hoje + "\nPIX|theo|zoe|600|" + hoje + "\n");
        Banco antigo = arquivo.carregar();
        conferir(antigo.buscar("zoe").getSaldo().equals(Dinheiro.ler("600"))
                && antigo.buscar("theo").getSaldo().equals(Dinheiro.ler("600")), "Pix histórico acima do limite atual");
        recusar(() -> antigo.operar("PIX", "theo", "zoe", "600", hoje), "Limite mantido após reabertura");
        Files.writeString(dados, "PIX|theo|zoe|601|" + hoje, StandardOpenOption.APPEND);
        try {
            arquivo.carregar();
            throw new AssertionError("Pix histórico sem saldo aceito");
        } catch (java.io.IOException esperado) {
            conferir(true, "Saldo ainda validado no histórico");
        }
        Files.writeString(dados,"inválido");
        try {
            arquivo.carregar();
            throw new AssertionError("Arquivo inválido aceito");
        } catch (java.io.IOException esperado) {
            conferir(Files.readString(dados).equals("inválido"), "Arquivo inválido preservado");
        }
        Files.delete(dados);
        Files.delete(pasta);
        System.out.println(total + " testes passaram.");
    }
}

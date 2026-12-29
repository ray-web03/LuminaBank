# Entenda o Lúmina Bank

## 1. Onde ficam as contas?

Abra [Banco.java](src/main/java/br/com/rayza/banco/services/Banco.java). Imagine que o banco acabou de abrir e ainda não cadastrou ninguém.

```java
private final List<Conta> contas = new ArrayList<>();
```

- List define o que uma lista permite fazer, como adicionar, percorrer e consultar elementos.
- `<Conta>` diz ao compilador que os elementos devem ser do tipo Conta ou de uma subclasse.
- ArrayList é a implementação concreta que cresce conforme você adiciona contas.
- final mantém a referência à mesma lista. Ainda podemos adicionar elementos com contas.add(nova).

Procure cadastrar. Como o primeiro número é 1001 + contas.size(), com duas contas o próximo número será 1003. Essa regra funciona aqui porque não há exclusão. Se fosse possível remover contas, seria preciso evitar a reutilização de números.

Em buscar, leia o laço como “para cada conta na lista, compare sua chave com a digitada”. O return interrompe a busca no primeiro resultado. Se terminar sem encontrar uma conta, o método lança uma exceção.

## 2. O que acontece quando uma regra falha?

Em Conta.java, localize validarSaida. Um saque de 600 com saldo de 500 chega à comparação valor.compareTo(saldo) > 0. O método lança uma IllegalArgumentException. A chamada de registrar nem chega a acontecer.

Em SimuladorBancario.java, procure o try dentro de entrar. Ele envolve a tentativa de executar a opção. O catch recebe a exceção e mostra a mensagem. Em seguida o while exibe o menu novamente. Uma IOException ao salvar é tratada fora desse menu e encerra a sessão para evitar continuar acumulando alterações sem salvá-las.

Experimento: tente sacar 600 na conta inicial da Zoe. Veja se apareceu uma linha no extrato e explique por quê.

## 3. Como o Pix funciona?

Leia os métodos nesta ordem.

1. `SimuladorBancario.pix` localiza o destinatário pela chave ou pelo número. `Conta.validarPix` confere o valor, o saldo e o limite antes de mostrar a confirmação. Cancelar retorna antes de movimentar dinheiro.
2. Banco.operar usa Dinheiro.ler para ler o valor decimal. O texto 25,50 vira 25.50, com precisão de centavos.
3. Conta.enviarPix verifica o destinatário, o saldo e o limite. A regra muda de acordo com o tipo de conta. `ContaCorrente` e `ContaPoupanca` estendem `Conta`. Cada classe implementa limitePix de um jeito. Isso é polimorfismo.
4. registrar soma um valor negativo na origem e um positivo no destino. BigDecimal é imutável. Por isso atribuímos o resultado de saldo.add(valor) de volta a saldo.
5. Cada lado cria uma Movimentacao. Um record reúne os dados de cada lançamento. O saldo registrado naquele instante não muda quando outra operação acontece.
6. `Conta.gravarEvento` registra um único Pix no `Historico` compartilhado pelas contas do banco. Assim, até uma chamada direta a `enviarPix` entra na próxima gravação.
7. `SimuladorBancario.salvar` chama `Arquivo.salvar` em segundo plano com `SwingWorker`. A janela de espera impede outra operação até o fim da gravação.
8. Ao reabrir o simulador, `Arquivo.carregar` chama `Banco.restaurar` para reconstruir os saldos. Um Pix antigo continua no extrato mesmo que o limite tenha diminuído. O simulador ainda verifica se havia saldo para a transferência.

## 4. Faça uma alteração sua

Em ContaPoupanca.java, altere temporariamente a constante `LIMITE_PIX` para `new BigDecimal("300.00")`. Entre na conta do Theo e deposite 600. Tente enviar 301 para Zoe e depois 300. Explique por que a primeira transferência foi recusada mesmo havendo saldo. Restaure o limite para 500.

### Como ler um teste JUnit 5

Abra [BancoTest.java](src/test/java/br/com/rayza/banco/services/BancoTest.java). Antes de cada caso, `@BeforeEach` cria contas novas. Assim, um saque em um teste não afeta o saldo disponível no próximo.

Em `transfereUmCentavoPorNumero`, observe como o teste encontra o destinatário, executa o Pix e compara os dois saldos com `assertEquals`. Já `assertThrows` verifica se uma operação inválida lança a exceção esperada.

Procure `recusaNumeroInexistente`. A anotação `@ParameterizedTest` repete o mesmo teste para cada entrada de `@ValueSource`. Como exercício, adicione `"1001a"` à lista e execute a classe pelo triângulo verde. O JUnit deve mostrar mais um caso aprovado.

Em [ArquivoTest.java](src/test/java/br/com/rayza/banco/services/ArquivoTest.java), `@TempDir` fornece uma pasta temporária para testar a gravação e a leitura sem alterar os dados do simulador.

## 5. Perguntas para treinar

- Por que há uma lista de contas no Banco e um extrato em cada Conta?
- Qual a diferença entre cancelar a janela e receber uma exceção?
- Como você provaria que o Pix não criou dinheiro?
- Por que o código público 1234 não protege dados reais?
- Se duas instâncias gravarem o mesmo arquivo, o que pode dar errado?

É uma simulação local para estudar. Em um banco real seriam necessários controles de acesso, armazenamento transacional e controle de concorrência, entre outros requisitos.

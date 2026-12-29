# Lúmina Bank

Simulador de operações bancárias em Java com janelas personalizadas em Swing (`JDialog`). O projeto explora orientação a objetos, validação de entradas, operações decimais com BigDecimal e leitura e escrita de arquivos. Desenvolvido com auxílio de IA para estudo.

## Executar no IntelliJ IDEA

1. Use um JDK 17 ou superior, com suporte a janelas. O projeto foi testado com o JDK 25 e compila para Java 17.
2. Clone com `git clone https://github.com/ray-web03/LuminaBank.git` ou extraia o ZIP. Abra a pasta que contém o [pom.xml](pom.xml).
3. Se o IntelliJ oferecer **Load Maven Project**, selecione essa opção e aguarde a sincronização. A primeira execução precisa de internet para baixar as dependências.
4. Em `src/main/java`, abra [SimuladorBancario.java](src/main/java/br/com/rayza/banco/main/SimuladorBancario.java) e clique no triângulo verde ao lado de `main`.
5. Para executar os testes no Windows, selecione a pasta `src/test/java` no painel **Project** e pressione **Ctrl+Shift+F10**. Também é possível executar um método de teste pelo triângulo verde.

## Maven e JUnit 5

O Maven Wrapper baixa a versão configurada do Maven. Na raiz do projeto, use o PowerShell com o JDK disponível no PATH ou em JAVA_HOME.

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean verify
java -jar target/lumina-bank.jar
```

O primeiro comando executa os testes. O segundo recompila, repete os testes e gera o JAR que o terceiro abre. No Linux e no macOS, substitua `.\mvnw.cmd` por `./mvnw`.

Os [72 casos de teste](src/test/java/br/com/rayza/banco) verificam cadastro, operações, histórico e valores monetários. Os testes de arquivo usam diretórios temporários. O Maven gera relatórios em `target/surefire-reports`.

## Demonstração

Use o código público **1234** para todas as contas. Não use dados ou senhas reais.

| Cliente | Conta | Chave | Tipo | Saldo inicial | Limite por Pix |
| --- | --- | --- | --- | ---: | ---: |
| Zoe | 1001 | zoe | Corrente | R$ 500,00 | R$ 2.000,00 |
| Theo | 1002 | theo | Poupança | R$ 100,00 | R$ 500,00 |

1. Entre na conta 1001 e selecione Pix. Escolha **Chave Pix** e digite `theo` ou selecione **Número da conta** e digite `1002`. Informe o valor `25,50`. Confira o destinatário e confirme.
2. Veja o comprovante fictício e consulte o extrato. O saldo da Zoe agora é R$ 474,50.
3. Saia da conta e entre em 1002. Confira o crédito e o saldo de R$ 125,50. Tente sacar 200 e observe a recusa.
4. Feche e abra novamente. Os lançamentos continuam no extrato.
5. Para cadastrar outra conta, use nome fictício, chave única de 3 a 20 caracteres alfanuméricos iniciada por letra sem acento e escolha o tipo. Anote o número gerado. A nova conta começa zerada.

## Estrutura e limites

- main recebe as entradas e exibe resultados.
- entities contém Cliente, Conta, as duas subclasses, Movimentacao e Historico.
- services contém Banco e Arquivo. Cada operação concluída atualiza o histórico local.
- utils contém Dinheiro. Digite reais sem separador de milhar, usando vírgula ou ponto decimal.

O arquivo lumina.txt fica na pasta de execução, normalmente a raiz do projeto. Os dados são fictícios e ficam em texto simples. Para recomeçar do zero, feche o programa e renomeie esse arquivo para guardar uma cópia fora do repositório. Use uma instância por vez. Ao reabrir o histórico, o simulador considera que os Pix gravados já foram autorizados. Ele verifica o saldo e as contas envolvidas, sem aplicar o limite de hoje a transferências antigas. O arquivo local não tem proteção contra edições manuais. Os limites foram inventados para o exercício. Não há juros, autenticação real, acesso à rede Pix ou transações financeiras reais.

[Guia de estudo](GUIA.md)

# Lúmina Bank

Simulador de operações bancárias em Java com janelas personalizadas em Swing (`JDialog`). O projeto explora orientação a objetos, validação de entradas, operações decimais com BigDecimal e leitura e escrita de arquivos. Desenvolvido com auxílio de IA para estudo.

## Executar no IntelliJ IDEA

1. Clone o repositório com `git clone https://github.com/ray-web03/LuminaBank.git` ou extraia o ZIP. Abra no IntelliJ a pasta que contém este README.
2. Use um JDK completo 17 ou superior, com suporte a janelas. O JDK 25 também serve.
3. Se necessário, clique com o botão direito em src e escolha **Mark Directory as → Sources Root**. Marque test como **Test Sources Root**.
4. Em src, abra br.com.rayza.banco.main → SimuladorBancario.java. Clique no triângulo verde ao lado de main. A interface abre em janelas do sistema.
5. Para testar as regras, execute separadamente o main de test/BancoTeste.java. O teste cria arquivos temporários próprios. A saída esperada é `37 testes passaram.`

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

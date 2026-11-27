# Cabe no bolso: planejador de despesas compartilhadas

Aplicação Java Swing para planejar um passeio em grupo: cadastra participantes e despesas, divide os custos (despesa fixa ou por pessoa), mostra o total de cada um e avisa quem passa do orçamento. Atividade final de Programação Orientada a Objetos (EAD Unifor).

Autor: Miguel de Freitas Rêbelo (matrícula 2641737)  
Repositório: https://github.com/miguel1235n/cabe-no-bolso

## Requisitos

- JDK 11 ou superior (testado com JDK 21). Para conferir: `java -version` e `javac -version`.
- Nenhuma dependência externa. Só a biblioteca padrão do Java (Swing, java.io, java.util).

## Organização das pastas

```
src/cabenobolso/
  model/        regras de negócio: Planejamento, Participante, Despesa (abstrata),
                DespesaFixa, DespesaPorPessoa, Resumo, SimuladorAlternativas, Dinheiro
  persistence/  RepositorioPlanejamento (interface) e PersistenciaArquivo (serialização)
  controller/   PlanejamentoController
  view/         JanelaPrincipal e painéis Swing (abas)
  test/         TestesCabeNoBolso (testes da seção 4) e CapturaTelas (prints)
dados/          exemplos já salvos: caso-referencia.cnb e cenario-proprio.cnb
docs/           diagrama-classes.png/.dot, relatório e evidências dos testes
```

## Compilar

Na raiz do projeto (Linux, macOS ou Git Bash):

```
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

No Windows (Prompt de Comando) basta rodar `compilar.bat`.

## Executar a aplicação

```
java -cp out cabenobolso.view.JanelaPrincipal
```

No Windows: `executar.bat`.

Como usar, na ordem:

1. Aba **Participantes**: informe código (número inteiro único), nome e orçamento, e clique em Cadastrar. Para alterar nome ou orçamento, selecione a linha, edite os campos e clique em Alterar.
2. Aba **Despesas**: informe descrição, valor, tipo (Fixa ou Por pessoa) e marque quem participa. Despesas opcionais precisam de prioridade.
3. Aba **Resumo**: mostra o custo total, o que cada pessoa paga em cada despesa, o total individual e a situação em relação ao orçamento.
4. Aba **Simulador (extra)**: mantém as essenciais e escolhe quais opcionais manter para que todos fiquem dentro do orçamento.
5. Menu **Arquivo**: Novo, Abrir, Salvar (arquivo `.cnb`) e atalhos para carregar os dois cenários de demonstração.

## Dados de exemplo

- `dados/caso-referencia.cnb`: passeio da turma da seção 4 da proposta (Ana, Bruno, Carla).
- `dados/cenario-proprio.cnb`: cenário fictício próprio (dia de praia, 4 participantes).

Para usá-los: Arquivo, Abrir, e escolha o arquivo. Roteiro alternativo sem arquivo: Arquivo, "Carregar caso de referência".

## Reproduzir os testes

```
java -cp out cabenobolso.test.TestesCabeNoBolso
```

Executa 28 verificações (caso de referência, centavos, entradas inválidas, alteração de orçamento, exclusão, salvar e reiniciar, problemas de arquivo, simulador). Cada caso mostra entrada, resultado esperado, resultado obtido e status. A saída também é gravada em `docs/evidencias/testes.tsv`, e a última execução está em `docs/evidencias/saida-testes.txt`. O comando termina com código 0 quando todos passam.

Se os acentos aparecerem trocados por `?` no console, rode com `java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out cabenobolso.test.TestesCabeNoBolso`.

Para gerar as capturas de tela da interface (precisa de display; em servidor sem tela use `xvfb-run -a`):

```
java -cp out cabenobolso.test.CapturaTelas docs/evidencias
```

## Decisões de projeto

- **Dinheiro em centavos inteiros** (`long`), sem `double`, para que os rateios somem exatamente o valor da despesa.
- **Centavos restantes** da despesa fixa vão um a um para os participantes de menor código (R$ 100,00 entre 1, 2 e 3 gera 33,34, 33,33 e 33,33).
- **Despesa é abstrata**; `DespesaFixa` e `DespesaPorPessoa` sobrescrevem `ratear()`. O restante do código só usa a referência do tipo `Despesa` (polimorfismo).
- **Despesas imutáveis**: editar cria uma nova despesa com o mesmo id e só substitui se tudo for válido, então uma edição recusada não altera nada.
- **Coleções**: `TreeMap<Integer, Participante>` (código único, ordem crescente), `ArrayList<Despesa>` (ordem de inclusão), `TreeSet<Integer>` por despesa (sem repetição, ordem crescente).
- **Persistência** por serialização com `serialVersionUID`; grava em arquivo temporário e só então substitui o destino. Falha ao carregar não altera o planejamento em uso.
- **Simulador**: busca exaustiva sobre os subconjuntos de opcionais (no máximo 2^10 = 1024), exata e sem alterar o planejamento original.

## Modelagem

Diagrama de classes em `docs/diagrama-classes.png` (fonte editável em `docs/diagrama-classes.dot`, gerado com Graphviz).

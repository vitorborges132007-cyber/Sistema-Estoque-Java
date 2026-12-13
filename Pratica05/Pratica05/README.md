# Prática 05 – Leitura e Escrita de Arquivos

Linguagem de Programação II (IMD/UFRN). Estoque de uma papelaria exportado de CSV para JSON,
usando apenas o JDK (`java.nio.file`), sem bibliotecas externas.

Autor: _preencha com o seu nome_

## Versão do JDK

```
openjdk version "21.0.12.1" 2026-08-18
```

(Se a sua versão for outra, troque pela saída do comando `java -version`. O código usa apenas
recursos do Java 11 em diante.)

## Estrutura

| Arquivo | Função |
|---|---|
| `Produto.java` | Dados de um produto (código, nome, preço, quantidade). |
| `ArquivoInvalidoException.java` | Exceção verificada para conteúdo inválido. |
| `Formato.java` | Interface fornecida (não alterada). |
| `FormatoCsv.java` | Serializa e desserializa o estoque em CSV. |
| `FormatoJson.java` | Serializa e desserializa o estoque em JSON (leitor escrito à mão). |
| `Estoque.java` | `salvar`, `carregar` e `valorTotal`; conhece apenas a interface `Formato`. |
| `Main.java` | Lê `produtos.csv`, mostra o total, gera `produtos.json` e lê de volta. |
| `TesteEstoque.java` | Testes com `assert`. |
| `produtos.csv` | Estoque inicial (na raiz do projeto). |
| `produtos.json` | Arquivo gerado pelo programa. |

## Como compilar e executar

Na raiz do projeto (onde está o `produtos.csv`):

```bash
javac -d out *.java
java -cp out Main
```

O `Main` imprime os produtos, o valor total (R$ 4823.20), gera o `produtos.json` e carrega esse
arquivo de volta, mostrando o mesmo valor total.

## Como executar os testes

```bash
javac -d out *.java
java -ea -cp out TesteEstoque
```

O `-ea` ativa os `assert`. Sem ele, o programa avisa e encerra. Se todos os testes passarem, a
última linha é `Todos os testes passaram.`

> A pasta `out/` contém os arquivos de bytecode (`.class`) e **não** deve ser incluída no ZIP de entrega.

## O que precisou mudar na classe `Estoque` para trocar CSV por JSON? Por quê?

**Nada.** A classe `Estoque` não conhece `FormatoCsv` nem `FormatoJson`: ela só recebe um objeto do
tipo da interface `Formato` e chama `serializar()` e `desserializar()`. A única mudança está em quem
chama: no `Main`, basta passar `new FormatoJson()` no lugar de `new FormatoCsv()`.

Isso acontece porque `Estoque` depende de uma abstração (a interface), e não de uma implementação
concreta. Para suportar um novo formato (XML, por exemplo), cria-se uma nova classe que implementa
`Formato`, sem alterar `Estoque`.

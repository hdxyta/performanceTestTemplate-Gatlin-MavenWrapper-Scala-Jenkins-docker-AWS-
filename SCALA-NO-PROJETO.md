# Scala No Projeto

Este arquivo adapta a explicacao de **data types em Scala** para o contexto real deste projeto:

- editor: **VS Code**
- build: **Maven Wrapper**
- ferramenta de performance: **Gatling**
- linguagem da simulacao: **Scala**

O objetivo aqui e te dar uma forma consistente de explicar **como Scala entra no projeto**, **como os tipos aparecem no dia a dia** e **o que realmente importa saber para falar com seguranca**.

## 1. Explicacao curta que voce pode usar

Neste projeto, o Scala e a linguagem usada para escrever a simulacao do Gatling.

O VS Code e apenas o editor.
Quem compila e executa o Scala de verdade e o **Maven**, usando os plugins configurados no `pom.xml`.

Entao o fluxo correto de explicar e:

1. escrevemos a simulacao em Scala
2. o VS Code ajuda a editar o arquivo
3. o comando `.\mvnw.cmd gatling:test` chama o Maven Wrapper
4. o Maven le o `pom.xml`
5. o plugin do Scala compila o codigo
6. o plugin do Gatling executa a simulacao
7. o Gatling gera o relatorio HTML em `target\gatling`

## 2. Onde o Scala aparece neste projeto

O principal arquivo Scala do projeto hoje e:

```text
src/test/scala/example/BasicSimulation.scala
```

Esse arquivo define a simulacao Gatling.

Exemplo do que ja existe:

```scala
val vu: Int = Integer.getInteger("vu", 1)
```

Aqui:

- `val` cria uma variavel imutavel
- `vu` e o nome da variavel
- `Int` e o tipo
- o valor final sera usado para definir quantos usuarios virtuais o teste vai disparar

Outro exemplo:

```scala
.baseUrl("https://api-ecomm.gatling.io")
```

Aqui o valor passado e uma `String`, ou seja, um texto.

## 3. O que sao data types em Scala

Data type e o tipo de valor que uma variavel ou metodo guarda ou retorna.

No Scala, isso importa porque a linguagem e **estaticamente tipada**.

Ou seja:

- o compilador tenta entender os tipos antes da execucao
- isso ajuda a pegar erro cedo
- isso deixa o codigo mais previsivel

Exemplo:

```scala
val users: Int = 10
```

Aqui o Scala entende que `users` e numero inteiro.

Se voce tentar colocar um texto no lugar:

```scala
val users: Int = "dez"
```

vai dar erro de compilacao.

## 4. O ponto importante que o curso explicou meio torto

O curso fala como se em Scala fosse obrigatorio sempre declarar o tipo explicitamente.

Nao e bem assim.

Scala consegue **inferir o tipo**:

```scala
val users = 10
```

O compilador entende sozinho que isso e `Int`.

Mas neste projeto, e totalmente aceitavel declarar explicitamente quando isso melhora a leitura:

```scala
val users: Int = 10
```

Para quem esta aprendendo, isso costuma deixar o codigo mais claro.

## 5. Os tipos que realmente importam para Gatling

Para este projeto, os tipos mais importantes sao:

### `Int`

Numero inteiro.

Exemplos:

```scala
val vu: Int = 1
val rampSeconds: Int = 30
```

Uso no Gatling:

- quantidade de usuarios
- tempo em segundos
- contadores

### `Long`

Numero inteiro maior.

Exemplo:

```scala
val bigNumber: Long = 9999999999L
```

Voce provavelmente nao vai usar muito no inicio com Gatling.

### `Double`

Numero decimal.

Exemplo:

```scala
val threshold: Double = 2.5
```

Normalmente aparece menos no comeco, mas pode ser util em calculos.

### `Boolean`

Valor verdadeiro ou falso.

Exemplo:

```scala
val debug: Boolean = true
```

Uso comum:

- ligar ou desligar comportamentos
- flags de controle

### `Char`

Um unico caractere.

Exemplo:

```scala
val initial: Char = 'P'
```

No Gatling, nao e um tipo muito comum.

### `String`

Texto.

Exemplos:

```scala
val baseUrl: String = "https://api-ecomm.gatling.io"
val requestName: String = "Session"
```

Esse e um dos tipos mais usados no projeto.

Uso comum:

- URLs
- endpoints
- nomes de cenarios
- nomes de requests
- tokens e headers
- massas de teste

### `Unit`

Equivale a "nao retorna valor util".

Parecido com `void` em Java.

Exemplo:

```scala
def logMessage(): Unit = {
  println("Executando")
}
```

No dia a dia do Gatling, voce pode ver isso em funcoes auxiliares.

## 6. Tipos que existem, mas nao precisam ser foco agora

### `AnyRef`

Representa tipos por referencia.

Existe no Scala, mas nao e algo que voce precisa dominar agora para escrever simulacoes Gatling.

### `Null`

Existe, mas em Scala moderno nao e o que se tenta incentivar.

No inicio, o melhor e entender que existe, mas nao construir seu aprendizado em cima disso.

### `Nothing`

Costuma aparecer quando um metodo nunca retorna normalmente, por exemplo quando sempre lanca excecao.

Exemplo:

```scala
def failNow(): Nothing = {
  throw new RuntimeException("erro")
}
```

E bom saber que existe, mas isso nao e prioridade para voce agora.

## 7. Como isso conecta com o VS Code

O VS Code nao "roda Scala sozinho".

Ele entra assim:

1. voce abre o projeto no VS Code
2. edita o arquivo `.scala`
3. o Metals ajuda com destaque, navegacao e suporte de Scala
4. voce roda `.\mvnw.cmd gatling:test` no terminal
5. o Maven compila e executa

Entao a forma certa de explicar e:

- **VS Code** = editor
- **Scala** = linguagem da simulacao
- **Maven Wrapper** = executor do build
- **Gatling** = ferramenta de performance

## 8. Como isso conecta com o `pom.xml`

O `pom.xml` e o arquivo que integra tudo.

Ele diz:

- qual versao do Gatling usar
- qual plugin do Scala usar
- qual plugin do Gatling usar
- como compilar os arquivos em `src/test/scala`

Ou seja:

- o Scala nao esta solto
- ele entra no projeto por configuracao do Maven
- o Gatling depende dessa compilacao para conseguir executar a simulacao

## 9. Como falar disso com consistencia

Se alguem te perguntar "como esse projeto funciona?", voce pode responder assim:

> Neste projeto eu escrevo os testes de performance em Scala. O VS Code e a IDE que eu uso para editar. A execucao nao depende da IDE, porque quem compila o Scala e roda o Gatling e o Maven Wrapper, a partir do `pom.xml`. Quando eu rodo `.\mvnw.cmd gatling:test`, o Maven compila a simulacao Scala e o Gatling executa o teste, gerando o relatorio HTML.

Se te perguntarem "por que tipos importam aqui?", voce pode responder assim:

> Porque Scala e estaticamente tipada. Isso ajuda a deixar o script mais previsivel. No Gatling eu uso muito `Int` para usuarios e tempo, `String` para URL e nomes de requests, `Boolean` para flags e ocasionalmente `Unit` em funcoes auxiliares.

## 10. Exemplos reais tirados do nosso projeto

### Exemplo 1: quantidade de usuarios

```scala
val vu: Int = Integer.getInteger("vu", 1)
```

Aqui:

- `vu` e a quantidade de usuarios virtuais
- o tipo e `Int`
- se nenhum valor for passado, ele usa `1`

### Exemplo 2: URL base

```scala
val httpProtocol = http
  .baseUrl("https://api-ecomm.gatling.io")
```

Aqui:

- a URL e uma `String`
- o Gatling usa isso como base para as chamadas HTTP

### Exemplo 3: nome do cenario

```scala
private val scenario1 = scenario("Scenario 1")
```

Aqui:

- `"Scenario 1"` e uma `String`
- esse texto nomeia o cenario do teste

### Exemplo 4: nome do request

```scala
.exec(http("Session").get("/session"))
```

Aqui:

- `"Session"` e uma `String`
- `"/session"` tambem e uma `String`

## 11. O que voce precisa saber agora

Se quiser resumir ao que realmente interessa neste momento:

1. Scala e a linguagem usada para escrever a simulacao
2. VS Code e so o editor
3. Maven Wrapper compila e executa o projeto
4. Gatling usa o codigo Scala compilado para rodar o teste
5. `Int` e muito usado para usuarios e tempos
6. `String` e muito usada para URL, endpoint e nomes
7. `Boolean` aparece em flags
8. `Unit` aparece quando uma funcao nao retorna valor util
9. `AnyRef`, `Null` e `Nothing` existem, mas nao sao prioridade para comecar com Gatling

## 12. O que vale a pena evitar ao explicar

Evite dizer:

- "o VS Code executa o Scala"
- "o Gatling roda direto do editor"
- "e obrigatorio sempre declarar tipo em Scala"
- "Null e uma parte central do Scala"

Prefira dizer:

- "o VS Code ajuda a editar"
- "o Maven compila e executa"
- "Scala pode inferir tipo, mas explicitar pode deixar mais claro"
- "no comeco, o mais importante para Gatling e entender `Int`, `String`, `Boolean` e `Unit`"

## 13. Frase final boa para entrevista ou explicacao tecnica

> Neste projeto, Scala e a linguagem de definicao dos testes de performance. O VS Code e a IDE usada para editar o codigo, mas a integracao real acontece via Maven Wrapper e `pom.xml`, que compilam o Scala e executam o Gatling. No uso pratico, os tipos mais importantes sao `Int`, `String`, `Boolean` e `Unit`, porque eles aparecem o tempo todo em usuarios virtuais, tempos, URLs, nomes de requests e funcoes auxiliares.

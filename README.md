Projeto de pôquer para a disciplina de Engenharia de Software.

Para iniciar a aplicação com um JDK 17 ou superior:

```sh
./mvnw spring-boot:run
```

Com a aplicação em execução, acesse o [Swagger](http://localhost:8080/swagger-ui.html)
para testar os endpoints manualmente.

## US02 - Login do jogador cadastrado

`POST /poker/login` autentica um jogador por meio de:

- validação de campos preenchidos;
- validação do formato do e-mail;
- busca do jogador cadastrado;
- validação da senha.

### Padrões de projeto

- **Fachada:** `JogadorService` é o ponto único utilizado pelo controller para cadastro,
  login e consulta de jogadores. Assim, o controller não acessa diretamente o repositório
  nem os validadores internos.
- **Chain of Responsibility:** `CadeiaValidacaoLogin` encadeia os validadores da
  autenticação. Cada elo decide se continua ou interrompe o fluxo.
- **Strategy:** `AvaliadorMao` seleciona a estratégia correta para contabilizar cada
  combinação do pôquer e determinar a melhor mão da rodada.

### Testes unitários

A implementação é coberta por testes unitários do controller, da fachada, da cadeia de
validadores e das estratégias de pontuação. Para executar toda a suíte:

```sh
./mvnw test
```

## US31 - Consulta de saldo

`GET /poker/jogadores/{idJogador}/saldo` retorna o identificador, o nome e o saldo atual
do jogador. O controller delega a consulta à fachada `JogadorService`, que acessa o
repositório e retorna um DTO, mantendo o modelo fora da camada HTTP.

O padrão **Chain of Responsibility** valida primeiro o identificador e depois verifica se
o jogador existe. Isso mantém as verificações sequenciais e interrompe a consulta no
primeiro erro, sem colocar essas regras no controller. A fachada continua coordenando a
operação e formando a resposta.

A contabilização de mãos permanece separada da consulta de saldo: o padrão **Strategy**
em `AvaliadorMao` avalia as dez combinações de pôquer e os testes em `AvaliadorMaoTest`
cobrem as possibilidades de pontuação.

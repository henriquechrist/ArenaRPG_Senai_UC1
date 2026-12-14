# Arena RPG

## Identificacao do projeto

- **Nome do projeto:** ARAM
- **Alunos:** Felipe Cordeiro, Henrique Chris, Igor Santana e Yago Pinto
- **Curso:** Desenvolimento de Sistemas
- **Professor(a):** Paulo Eduardo Santos
- **Instituicao/unidade:** SENAI Petrópolis

## Sobre o projeto

Jogo de RPG em modo texto, feito em Java, no qual o jogador escolhe uma classe e
enfrenta ondas de inimigos. O projeto demonstra heranca, sobrescrita de metodos,
arrays, ciclos e entrada de dados pelo console.

## Como jogar

1. Inicie o programa e informe o nome do personagem.
2. Escolha uma classe: Guerreiro, Mago, Arqueiro ou Barbaro.
3. O atributo inicial da classe e definido automaticamente como 5; o personagem
   comeca no nivel 1.
4. Cada onda tem tres inimigos. Escolha um alvo para atacar; os inimigos vivos
   contra-atacam no turno.
5. Cada inimigo derrotado concede uma moeda. A cada cinco abates, o jogador e
   os inimigos restantes sobem de nivel.
6. A loja da Yumi vende pocoes por 2 moedas. Cada pocao recupera metade da vida
   maxima do personagem.
7. Fugir encerra a onda atual, nao concede moeda pela fuga e reduz o nivel da
   proxima onda (sem passar do nivel 1).
8. Ao encerrar o jogo ou ser derrotado, o programa exibe o relatorio da partida.

## Sistema de combate D20

Cada ataque, do jogador ou de um inimigo, rola um dado de vinte lados (D20).
O nivel do atacante e somado ao resultado do dado; o ataque acerta quando esse
total atinge pelo menos `10 + defesa do alvo`. Um resultado natural 1 sempre erra,
e um resultado natural 20 e um acerto critico que dobra o dano.

O codigo usa `java.util.Random` exclusivamente para simular a rolagem
imprevisivel do D20. Isso permite que os ataques acertem, errem ou sejam criticos
de forma variada, como em uma partida de RPG. Os nomes dos inimigos continuam em
sequencia e nao usam sorteio.

## Classes de personagem

- **Guerreiro:** dano baseado no nivel e na forca.
- **Mago:** dano baseado no nivel e no poder magico.
- **Arqueiro:** dano baseado no nivel e na precisao.
- **Barbaro:** causa dano dobrado quando sua vida fica abaixo da metade.
- **Inimigo:** personagem generico com nome de exemplo, nivel, vida, defesa e
  dano proprios.

## Executar

Requer um JDK instalado. No terminal, a partir da pasta `ArenaRpg`, compile e
execute:

```powershell
javac -d bin src\sistemarpg\*.java
java -cp bin sistemarpg.Sistema
```

No VS Code, tambem e possivel abrir `src\sistemarpg\Sistema.java` e executar a
classe `Sistema`.

## Estrutura

- `src\sistemarpg\Sistema.java`: cadastro, menu e fluxo da partida.
- `src\sistemarpg\Arena.java`: cadastro, busca, ataques e relatorio.
- `src\sistemarpg\Personagem.java`: superclasse com os dados comuns.
- `src\sistemarpg\Guerreiro.java`, `Mago.java`, `Arqueiro.java` e `Barbaro.java`:
  subclasses jogaveis.
- `src\sistemarpg\Inimigo.java`: subclasse usada para criar inimigos genericos.

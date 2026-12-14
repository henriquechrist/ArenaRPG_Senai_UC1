# Arena RPG

## Identificacao do projeto

- **Nome do projeto:** ARAM
- **Alunos:** Felipe Cordeiro, Henrique Christ, Igor Santana e Yago Pinto
- **Curso:** Desenvolvimento de Sistemas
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
   os inimigos restantes sobem de nivel e a loja da Yumi fica disponivel.
6. A loja da Yumi vende pocoes por 2 moedas. Cada pocao recupera metade da vida
   maxima do personagem. A loja tambem aparece quando o jogador foge.
7. Fugir encerra a onda atual, nao concede moeda pela fuga e reduz o nivel da
   proxima onda (sem passar do nivel 1).
8. Ao encerrar o jogo ou ser derrotado, o programa exibe o relatorio da partida.

## Sistema de combate D20

Cada ataque rola um dado de vinte lados (D20). O jogador e os inimigos usam
regras diferentes para manter as ondas equilibradas.

**Ataques do jogador:**

- **1 a 5:** erra e nao causa dano.
- **6 a 9:** dano base multiplicado por 1,2.
- **10 a 19:** dano base multiplicado por 1,5.
- **20:** instakill; derrota o alvo imediatamente.

**Ataques dos inimigos:**

- **1 a 10:** erra e nao causa dano.
- **11 a 19:** dano base multiplicado por 0,5.
- **20:** dano base sem multiplicador; nao causa instakill.

Nos ataques que causam dano, a defesa do alvo e descontada depois da
multiplicacao, e o dano minimo aplicado e 1. Os inimigos erram com mais
frequencia e causam menos dano para compensar os tres ataques por turno. O
codigo usa `java.util.Random` exclusivamente para simular a rolagem do D20; os
nomes dos inimigos continuam em sequencia e nao usam sorteio.

## Classes de personagem

- **Guerreiro:** vida `60 + nivel x 10`, defesa 8, dano `nivel x 2 + forca x 3`.
- **Mago:** vida `40 + nivel x 10`, defesa 3, dano `nivel x 2 + poder magico x 4`.
- **Arqueiro:** vida `50 + nivel x 10`, defesa 5, dano `nivel x 3 + precisao x 3`.
- **Barbaro:** vida `70 + nivel x 10`, defesa 4, dano `nivel x 2 + furia x 3`;
  causa dano dobrado quando sua vida fica abaixo da metade.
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

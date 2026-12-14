package sistemarpg;

import java.util.Random;

// Controla os personagens ativos, os ataques e o relatorio da batalha.
public class Arena {
    // Usado somente para simular as rolagens do dado de vinte lados.
    private static final Random DADO = new Random();

    // Guarda o jogador e os inimigos que ainda estao ativos.
    private Personagem[] lugares;
    // Soma a vida perdida pelos alvos durante os ataques.
    private int danoTotal;

    // Cria os dez lugares disponiveis para personagens.
    public Arena() {
        lugares = new Personagem[10];
    }

    // Cadastra o personagem no primeiro lugar livre.
    public boolean cadastrar(Personagem personagem) {
        for (int i = 0; i < lugares.length; i++) {
            if (lugares[i] == null) {
                lugares[i] = personagem;
                return true;
            }
        }
        return false;
    }

    // Libera o lugar ocupado pelo personagem informado.
    public void remover(Personagem personagem) {
        for (int i = 0; i < lugares.length; i++) {
            if (lugares[i] == personagem) {
                lugares[i] = null;
                return;
            }
        }
    }

    // Procura um personagem ativo pelo nome.
    public Personagem buscar(String nome) {
        for (int i = 0; i < lugares.length; i++) {
            if (lugares[i] != null
                    && lugares[i].getNome().equalsIgnoreCase(nome)) {
                return lugares[i];
            }
        }
        return null;
    }

    // Exibe todos os personagens cadastrados na arena.
    public void listar() {
        for (int i = 0; i < lugares.length; i++) {
            if (lugares[i] != null) {
                System.out.println(lugares[i]);
            }
        }
    }

    // Aplica o dano do atacante, descontando a defesa do alvo.
    public int atacar(Personagem atacante, Personagem alvo) {
        int resultadoDado = DADO.nextInt(20) + 1;
        int totalAtaque = resultadoDado + atacante.getNivel();
        int dificuldade = 10 + alvo.getDefesa();

        System.out.println("\n" + atacante.getNome() + " rola o D20: "
                + resultadoDado + " + nivel " + atacante.getNivel()
                + " = " + totalAtaque + " (dificuldade " + dificuldade + ").");

        if (resultadoDado == 1
                || (resultadoDado != 20 && totalAtaque < dificuldade)) {
            if (resultadoDado == 1) {
                System.out.println("Falha critica! O ataque errou.");
            } else {
                System.out.println("O ataque errou.");
            }
            return 0;
        }

        int dano = atacante.calcularDano() - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }
        if (resultadoDado == 20) {
            dano *= 2;
            System.out.println("Acerto critico! Dano dobrado.");
        } else {
            System.out.println("Ataque acertou!");
        }

        int vidaAntes = alvo.getVida();
        alvo.receberDano(dano);
        int vidaPerdida = vidaAntes - alvo.getVida();
        if (!(atacante instanceof Inimigo)) {
            danoTotal += vidaPerdida;
        }

        System.out.println(atacante.getNome() + " causa " + vidaPerdida
                + " de dano em " + alvo.getNome() + ".");
        System.out.println("Vida de " + alvo.getNome() + ": "
                + alvo.getVida() + "/" + alvo.getVidaInicial());
        return vidaPerdida;
    }

    // Mostra os resultados da partida quando ela termina.
    public void relatorio(Personagem jogador, int abates, int moedas) {
        System.out.println("\n========== RELATORIO FINAL ==========");
        System.out.println("Personagem: " + jogador.getNome());
        System.out.println("Classe: " + jogador.getClass().getSimpleName());
        System.out.println("Nivel final: " + jogador.getNivel());
        System.out.println("Abates: " + abates);
        System.out.println("Moedas: " + moedas);
        System.out.println("Dano causado: " + danoTotal);
        System.out.println("Vida final: " + jogador.getVida()
                + "/" + jogador.getVidaInicial());
        System.out.println("=====================================");
    }
}

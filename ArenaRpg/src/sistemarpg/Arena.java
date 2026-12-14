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
    public void atacar(Personagem atacante, Personagem alvo) {
        int resultadoDado = DADO.nextInt(20) + 1;
        boolean inimigoAtacando = atacante instanceof Inimigo;

        System.out.println("\n" + atacante.getNome()
                + " rolou " + resultadoDado + " no D20.");

        int limiteErro = inimigoAtacando ? 10 : 5;
        if (resultadoDado <= limiteErro) {
            System.out.println("Errou! O ataque nao causou dano.");
            return;
        }

        int vidaAntes = alvo.getVida();
        if (resultadoDado == 20 && !inimigoAtacando) {
            System.out.println("INSTAKILL! " + alvo.getNome()
                    + " foi derrotado instantaneamente!");
            alvo.receberDano(alvo.getVida());
        } else {
            double multiplicador;
            if (inimigoAtacando) {
                multiplicador = resultadoDado == 20 ? 1.0 : 0.5;
            } else if (resultadoDado <= 9) {
                multiplicador = 1.2;
            } else {
                multiplicador = 1.5;
            }

            int dano = (int) Math.round(
                    atacante.calcularDano() * multiplicador);
            dano -= alvo.getDefesa();
            System.out.println("Multiplicador do D20: "
                    + multiplicador + "x.");
            if (dano < 1) {
                dano = 1;
            }
            alvo.receberDano(dano);
            if (inimigoAtacando && resultadoDado == 20) {
                System.out.println("Acerto forte do inimigo!");
            }
        }

        int vidaPerdida = vidaAntes - alvo.getVida();
        if (!(atacante instanceof Inimigo)) {
            danoTotal += vidaPerdida;
        }

        System.out.println(atacante.getNome() + " causou " + vidaPerdida
                + " de dano em " + alvo.getNome() + ".");
        System.out.println("Vida de " + alvo.getNome() + ": "
                + alvo.getVida() + "/" + alvo.getVidaInicial());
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

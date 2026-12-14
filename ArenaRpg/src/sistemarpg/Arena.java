package sistemarpg;

// Controla os personagens ativos e os ataques da batalha.
public class Arena {
    private Personagem[] lugares;
    private int danoTotal;

    public Arena() {
        lugares = new Personagem[10];
    }

    public boolean cadastrar(Personagem personagem) {
        for (int i = 0; i < lugares.length; i++) {
            if (lugares[i] == null) {
                lugares[i] = personagem;
                return true;
            }
        }
        return false;
    }

    public void remover(Personagem personagem) {
        for (int i = 0; i < lugares.length; i++) {
            if (lugares[i] == personagem) {
                lugares[i] = null;
                return;
            }
        }
    }

    public Personagem buscar(String nome) {
        for (int i = 0; i < lugares.length; i++) {
            if (lugares[i] != null
                    && lugares[i].getNome().equalsIgnoreCase(nome)) {
                return lugares[i];
            }
        }
        return null;
    }

    public void listar() {
        for (int i = 0; i < lugares.length; i++) {
            if (lugares[i] != null) {
                System.out.println(lugares[i]);
            }
        }
    }

    public int atacar(Personagem atacante, Personagem alvo) {
        int dano = atacante.calcularDano() - alvo.getDefesa();
        if (dano < 1) {
            dano = 1;
        }

        int vidaAntes = alvo.getVida();
        alvo.receberDano(dano);
        int vidaPerdida = vidaAntes - alvo.getVida();
        danoTotal += vidaPerdida;

        System.out.println(atacante.getNome() + " causa " + vidaPerdida
                + " de dano em " + alvo.getNome() + ".");
        System.out.println("Vida de " + alvo.getNome() + ": "
                + alvo.getVida() + "/" + alvo.getVidaInicial());
        return vidaPerdida;
    }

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

package sistemarpg;

// Superclasse com os dados e comportamentos comuns dos personagens.
public class Personagem {
    private String nome;
    private int nivel;
    private int vida;
    private int vidaInicial;
    private int defesa;

    public Personagem(String nome, int nivel, int vidaInicial, int defesa) {
        this.nome = nome;
        this.nivel = nivel;
        this.vida = vidaInicial;
        this.vidaInicial = vidaInicial;
        this.defesa = defesa;
    }

    public String getNome() {
        return nome;
    }

    public int getNivel() {
        return nivel;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaInicial() {
        return vidaInicial;
    }

    public int getDefesa() {
        return defesa;
    }

    public void subirNivel() {
        nivel++;
        vidaInicial += 10;
        vida += 10;
    }

    // As subclasses sobrescrevem este metodo com o dano de cada classe.
    public int calcularDano() {
        return 0;
    }

    public void receberDano(int dano) {
        if (dano > 0) {
            if (dano >= vida) {
                vida = 0;
            } else {
                vida -= dano;
            }
        }
    }

    public void curar(int quantidade) {
        if (quantidade > 0) {
            vida += quantidade;
            if (vida > vidaInicial) {
                vida = vidaInicial;
            }
        }
    }

    @Override
    public String toString() {
        return "Personagem{"
                + "nome='" + nome + '\''
                + ", nivel=" + nivel
                + ", vida=" + vida
                + ", vidaInicial=" + vidaInicial
                + ", defesa=" + defesa
                + '}';
    }
}

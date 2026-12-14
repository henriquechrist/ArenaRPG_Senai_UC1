package sistemarpg;

// Inimigo generico que herda vida, defesa e nivel de Personagem.
public class Inimigo extends Personagem {
    private static final String[] NOMES = {
        "Goblin", "Lobo Cinzento", "Bandido", "Esqueleto",
        "Orc", "Slime", "Morcego Sombrio", "Golem de Pedra"
    };
    private static int proximoNome;

    private int forca;

    public Inimigo(String nome, int nivel) {
        super(nome, nivel, 30 + nivel * 10, 1 + nivel);
        forca = 4;
    }

    public static Inimigo criar(int nivel) {
        String nome = NOMES[proximoNome % NOMES.length];
        proximoNome++;
        return new Inimigo(nome, nivel);
    }

    @Override
    public int calcularDano() {
        return getNivel() * 2 + forca * 2;
    }

    @Override
    public void subirNivel() {
        super.subirNivel();
        forca++;
    }
}

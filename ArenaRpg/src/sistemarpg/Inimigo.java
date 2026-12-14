package sistemarpg;

// Inimigo generico que herda vida, defesa e nivel de Personagem.
public class Inimigo extends Personagem {
    // Nomes de exemplo usados em sequencia para identificar os inimigos.
    private static final String[] NOMES = {
        "Minion", "Lobo", "Baron", "Smolder",
        "Morgana", "Yasuo", "Blitzcrank", "Gragas"
    };
    // Indice do proximo nome, que avanca a cada inimigo criado.
    private static int proximoNome;

    // Atributo usado no calculo do ataque do inimigo.
    private int forca;

    // Define os atributos do inimigo conforme o nivel recebido.
    public Inimigo(String nome, int nivel) {
        super(nome, nivel, 30 + nivel * 10, 1 + nivel);
        forca = 4;
    }

    // Cria um inimigo com o proximo nome da lista.
    public static Inimigo criar(int nivel) {
        String nome = NOMES[proximoNome % NOMES.length];
        proximoNome++;
        return new Inimigo(nome, nivel);
    }

    @Override
    public int calcularDano() {
        // Dano do inimigo baseado em seu nivel e forca.
        return getNivel() * 2 + forca * 2;
    }

    // Ao subir de nivel, tambem aumenta a forca do inimigo.
    @Override
    public void subirNivel() {
        super.subirNivel();
        forca++;
    }
}

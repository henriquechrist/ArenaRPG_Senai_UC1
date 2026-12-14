package sistemarpg;

// Subclasse de Personagem: calcula o dano com base no nivel e na forca.
public class Guerreiro extends Personagem {
    // Atributo que aumenta o dano do guerreiro.
    private int forca;

    // Define a vida e a defesa iniciais especificas do guerreiro.
    public Guerreiro(String nome, int nivel, int forca) {
        super(nome, nivel, 60 + nivel * 10, 8);
        this.forca = forca;
    }

    // Retorna a forca usada no calculo de dano.
    public int getForca() {
        return forca;
    }

    @Override
    public int calcularDano() {
        // Dano do guerreiro: nivel vezes dois mais forca vezes tres.
        return getNivel() * 2 + forca * 3;
    }
}

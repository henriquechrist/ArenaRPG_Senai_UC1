package sistemarpg;

// Subclasse de Personagem: calcula o dano com base no nivel e na forca.
public class Guerreiro extends Personagem {
    private int forca;

    public Guerreiro(String nome, int nivel, int forca) {
        super(nome, nivel, 60 + nivel * 10, 8);
        this.forca = forca;
    }

    public int getForca() {
        return forca;
    }

    @Override
    public int calcularDano() {
        return getNivel() * 2 + forca * 3;
    }
}

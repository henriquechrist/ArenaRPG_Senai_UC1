package sistemarpg;

// Subclasse de Personagem: calcula o dano com base no nivel e no poder magico.
public class Mago extends Personagem {
    private int poderMagico;

    public Mago(String nome, int nivel, int poderMagico) {
        super(nome, nivel, 40 + nivel * 10, 3);
        this.poderMagico = poderMagico;
    }

    public int getPoderMagico() {
        return poderMagico;
    }

    @Override
    public int calcularDano() {
        return getNivel() * 2 + poderMagico * 4;
    }
}

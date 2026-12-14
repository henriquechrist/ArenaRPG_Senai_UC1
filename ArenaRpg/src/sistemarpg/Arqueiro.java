package sistemarpg;

// Subclasse de Personagem: calcula o dano com base no nivel e na precisao.
public class Arqueiro extends Personagem {
    private int precisao;

    public Arqueiro(String nome, int nivel, int precisao) {
        super(nome, nivel, 50 + nivel * 10, 5);
        this.precisao = precisao;
    }

    public int getPrecisao() {
        return precisao;
    }

    @Override
    public int calcularDano() {
        return getNivel() * 3 + precisao * 3;
    }
}

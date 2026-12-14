package sistemarpg;

// Subclasse de Personagem: calcula o dano com base no nivel e no poder magico.
public class Mago extends Personagem {
    // Atributo que representa o poder magico do personagem.
    private int poderMagico;

    // Define a vida e a defesa iniciais especificas do mago.
    public Mago(String nome, int nivel, int poderMagico) {
        super(nome, nivel, 40 + nivel * 10, 3);
        this.poderMagico = poderMagico;
    }

    // Retorna o poder magico usado no calculo de dano.
    public int getPoderMagico() {
        return poderMagico;
    }

    @Override
    public int calcularDano() {
        // Dano do mago: nivel vezes dois mais poder magico vezes quatro.
        return getNivel() * 2 + poderMagico * 4;
    }
}

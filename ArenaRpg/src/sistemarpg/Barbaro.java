package sistemarpg;

// Subclasse de Personagem: dobra o dano quando a vida fica abaixo da metade.
public class Barbaro extends Personagem {
    // Atributo que representa a furia do personagem.
    private int furia;

    // Define a vida e a defesa iniciais especificas do barbaro.
    public Barbaro(String nome, int nivel, int furia) {
        super(nome, nivel, 70 + nivel * 10, 4);
        this.furia = furia;
    }

    // Retorna a furia usada no calculo de dano.
    public int getFuria() {
        return furia;
    }

    @Override
    public int calcularDano() {
        // Calcula o dano normal e dobra quando a vida fica abaixo da metade.
        int dano = getNivel() * 2 + furia * 3;
        if (getVida() < getVidaInicial() / 2.0) {
            dano *= 2;
        }
        return dano;
    }
}

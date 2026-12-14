package sistemarpg;

// Subclasse de Personagem: calcula o dano com base no nivel e na precisao.
public class Arqueiro extends Personagem {
    // Atributo que representa a precisao dos ataques a distancia.
    private int precisao;

    // Define a vida e a defesa iniciais especificas do arqueiro.
    public Arqueiro(String nome, int nivel, int precisao) {
        super(nome, nivel, 50 + nivel * 10, 5);
        this.precisao = precisao;
    }

    // Retorna a precisao usada no calculo de dano.
    public int getPrecisao() {
        return precisao;
    }

    @Override
    public int calcularDano() {
        // Dano do arqueiro: nivel vezes tres mais precisao vezes tres.
        return getNivel() * 3 + precisao * 3;
    }
}

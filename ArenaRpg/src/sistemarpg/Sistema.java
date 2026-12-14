package sistemarpg;                         // Sistema RPG

public class Personagem {
    // Códigos de cores ANSI para deixar o console bonito (sem bibliotecas externas)
    public static final String RESET = "\u001B[0m";
    public static final String NEGRITO = "\u001B[1m";
    public static final String VERDE = "\u001B[32m";
    public static final String AMARELO = "\u001B[33m";
    public static final String VERMELHO = "\u001B[31m";
    public static final String CIANO = "\u001B[36m";
    public static final String CINZA = "\u001B[90m";

    // Atributos obrigatórios do projeto
    private String nome;
    private int nivel;
    private int vida;
    private int vidaInicial;
    private int defesa;

    // Estatísticas extras do sistema de vida
    private int danoTotalRecebido;
    private int curaTotalRecebida;
    private int golpesRecebidos;
    private int pocoesUsadas;

    public Personagem(String nome, int nivel, int vidaInicial, int defesa) {
        this.nome = nome;
        this.nivel = nivel;
        this.vidaInicial = Math.max(1, vidaInicial);
        this.vida = this.vidaInicial;
        this.defesa = Math.max(0, defesa);
        this.danoTotalRecebido = 0;
        this.curaTotalRecebida = 0;
        this.golpesRecebidos = 0;
        this.pocoesUsadas = 0;
    }

    // --- Getters obrigatórios ---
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

    // --- Getters das estatísticas extras ---
    public int getDanoTotalRecebido() {
        return danoTotalRecebido;
    }

    public int getCuraTotalRecebida() {
        return curaTotalRecebida;
    }

    public int getGolpesRecebidos() {
        return golpesRecebidos;
    }

    public int getPocoesUsadas() {
        return pocoesUsadas;
    }

    public String getNomeClasse() {
        return this.getClass().getSimpleName();
    }

    // --- Combate e Sistema de Vida ---

    public int calcularDano() {
        return 0; // Sobrescrito com @Override nas subclasses
    }

    public void receberDano(int dano) {
        if (dano <= 0 || !estaVivo()) {
            return;
        }
        int vidaAntes = this.vida;
        this.vida = Math.max(0, this.vida - dano);
        this.danoTotalRecebido += (vidaAntes - this.vida);
        this.golpesRecebidos++;
    }

    public int curar(int quantidade) {
        if (quantidade <= 0 || !estaVivo() || estaComVidaCheia()) {
            return 0;
        }
        int vidaAntes = this.vida;
        this.vida = Math.min(this.vidaInicial, this.vida + quantidade);
        int recuperado = this.vida - vidaAntes;
        this.curaTotalRecebida += recuperado;
        this.pocoesUsadas++;
        return recuperado;
    }

    // --- Estados e Cálculos de Vida ---

    public boolean estaVivo() {
        return this.vida > 0;
    }

    public boolean estaDerrotado() {
        return this.vida == 0;
    }

    public boolean estaComVidaCheia() {
        return this.vida == this.vidaInicial;
    }

    public boolean estaAbaixoDaMetade() {
        return this.vida < (this.vidaInicial / 2.0);
    }

    public boolean estaCritico() {
        return estaVivo() && getPercentualVida() <= 25.0;
    }

    public int getVidaPerdida() {
        return this.vidaInicial - this.vida;
    }

    public double getPercentualVida() {
        return (this.vida * 100.0) / this.vidaInicial;
    }

    public String getCorVida() {
        if (!estaVivo()) {
            return CINZA;
        }
        double percentual = getPercentualVida();
        if (percentual > 50.0) {
            return VERDE;
        } else if (percentual > 25.0) {
            return AMARELO;
        } else {
            return VERMELHO;
        }
    }

    public String getStatusVida() {
        if (!estaVivo()) {
            return CINZA + "[DERROTADO]" + RESET;
        } else if (estaCritico()) {
            return VERMELHO + NEGRITO + "[CRÍTICO!]" + RESET;
        } else if (estaAbaixoDaMetade()) {
            return AMARELO + "[FERIDO]" + RESET;
        } else {
            return VERDE + "[SAUDÁVEL]" + RESET;
        }
    }

    public String getBarraDeVida() {
        int totalBlocos = 15;
        int blocosCheios = (int) Math.round((this.vida * totalBlocos) / (double) this.vidaInicial);
        String cor = getCorVida();
        String barra = cor + "[";

        for (int i = 0; i < totalBlocos; i++) {
            if (i < blocosCheios) {
                barra += "█";
            } else {
                barra += "░";
            }
        }

        int percentual = (int) Math.round(getPercentualVida());
        return barra + "]" + RESET + " " + this.vida + "/" + this.vidaInicial + " (" + percentual + "%)";
    }

    // Card completo para usar na opção 3 (Buscar personagem)
    public String getFichaDetalhada() {
        return CIANO + "╔══════════════════════════════════════════════╗\n" + RESET
                + CIANO + "║ " + RESET + NEGRITO + getNomeClasse().toUpperCase() + " - " + nome + RESET + " (Nível " + nivel + ")\n"
                + CIANO + "╠══════════════════════════════════════════════╣\n" + RESET
                + CIANO + "║ " + RESET + "HP:     " + getBarraDeVida() + "\n"
                + CIANO + "║ " + RESET + "Status: " + getStatusVida() + "\n"
                + CIANO + "║ " + RESET + "Defesa: " + defesa + " | Dano Base: " + calcularDano() + "\n"
                + CIANO + "╠══════════════════════════════════════════════╣\n" + RESET
                + CIANO + "║ " + RESET + "Golpes sofridos: " + golpesRecebidos + " | Dano recebido: " + danoTotalRecebido + "\n"
                + CIANO + "║ " + RESET + "Poções usadas:   " + pocoesUsadas + " | Vida curada:   " + curaTotalRecebida + "\n"
                + CIANO + "╚══════════════════════════════════════════════╝" + RESET;
    }

    // Resumo em 1 linha para usar na opção 2 (Listar personagens)
    @Override
    public String toString() {
        return NEGRITO + getNomeClasse() + RESET
                + " | " + nome
                + " | Nv." + nivel
                + " | HP: " + getBarraDeVida()
                + " " + getStatusVida()
                + " | Def: " + defesa;
    }
}

package sistemarpg;

import java.util.Scanner;

// Faz o cadastro inicial e conduz o jogo pelo console.
public class Sistema {
    // Cada onda comeca com tres inimigos.
    private static final int INIMIGOS_POR_ONDA = 3;

    // Ponto de entrada do programa: cadastra o jogador e inicia a batalha.
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Personagem jogador = cadastrarPersonagem(scanner);
        Arena arena = new Arena();
        iniciarBatalha(jogador, arena, scanner);
    }

    // Repete o cadastro ate que uma classe valida seja escolhida.
    private static Personagem cadastrarPersonagem(Scanner scanner) {
        Personagem jogador = null;

        while (jogador == null) {
            System.out.println("\n===== CADASTRO DO PERSONAGEM =====");
            System.out.print("Nome: ");
            String nome = scanner.nextLine();

            System.out.println("Escolha sua classe (nivel inicial: 1):");
            System.out.println("1 - Guerreiro");
            System.out.println("2 - Mago");
            System.out.println("3 - Arqueiro");
            System.out.println("4 - Barbaro");
            int classe = Integer.parseInt(scanner.nextLine());

            // Mantem todas as classes com o mesmo atributo inicial.
            int atributo = 5;
            System.out.println("Atributo inicial da classe: " + atributo);

            switch (classe) {
                case 1:
                    jogador = new Guerreiro(nome, 1, atributo);
                    break;
                case 2:
                    jogador = new Mago(nome, 1, atributo);
                    break;
                case 3:
                    jogador = new Arqueiro(nome, 1, atributo);
                    break;
                case 4:
                    jogador = new Barbaro(nome, 1, atributo);
                    break;
                default:
                    System.out.println("Classe invalida. Tente novamente.");
                    break;
            }
        }

        System.out.println("\nPersonagem cadastrado no nivel 1:");
        System.out.println(jogador.getClass().getSimpleName() + " "
                + jogador.getNome() + " | Vida: " + jogador.getVida()
                + " | Defesa: " + jogador.getDefesa());
        return jogador;
    }

    // Executa as ondas, turnos, fugas, recompensas e condicao de derrota.
    private static void iniciarBatalha(
            Personagem jogador, Arena arena, Scanner scanner) {
        int abates = 0;
        int moedas = 0;
        int nivelInimigos = 1;
        Inimigo[] inimigos = criarOnda(arena, nivelInimigos);
        anunciarOnda(jogador, nivelInimigos);

        while (jogador.getVida() > 0) {
            System.out.println("\n===== TURNO DE BATALHA =====");
            mostrarInimigos(inimigos);
            System.out.println("Sua vida: " + jogador.getVida()
                    + "/" + jogador.getVidaInicial());
            System.out.println("Moedas: " + moedas);
            System.out.println("1 - Atacar");
            System.out.println("2 - Fugir para a loja da Yumi");
            System.out.println("0 - Encerrar jogo");
            System.out.print("Escolha: ");
            int opcao = Integer.parseInt(scanner.nextLine());

            if (opcao == 0) {
                break;
            }

            if (opcao == 2) {
                // Fugir remove os inimigos restantes e reduz o nivel da proxima onda.
                for (int i = 0; i < inimigos.length; i++) {
                    if (inimigos[i] != null) {
                        arena.remover(inimigos[i]);
                        inimigos[i] = null;
                    }
                }
                if (nivelInimigos > 1) {
                    nivelInimigos--;
                }
                System.out.println("Voce perdeu a onda. A fuga nao concede "
                        + "moedas nem nivel; suas moedas atuais sao mantidas.");
                System.out.println("A proxima onda sera nivel "
                        + nivelInimigos + ".");
                moedas = abrirLojaYumi(jogador, moedas, scanner);
                inimigos = criarOnda(arena, nivelInimigos);
                anunciarOnda(jogador, nivelInimigos);
                continue;
            }

            if (opcao != 1) {
                System.out.println("Opcao invalida.");
                continue;
            }

            System.out.print("Numero do inimigo para atacar: ");
            int alvo = Integer.parseInt(scanner.nextLine()) - 1;
            if (alvo < 0 || alvo >= inimigos.length || inimigos[alvo] == null) {
                System.out.println("Escolha um inimigo que ainda esteja vivo.");
                continue;
            }

            Inimigo inimigoAtacado = inimigos[alvo];
            arena.atacar(jogador, inimigoAtacado);
            if (inimigoAtacado.getVida() == 0) {
                // Cada inimigo derrotado concede um abate e uma moeda.
                arena.remover(inimigoAtacado);
                inimigos[alvo] = null;
                abates++;
                moedas++;
                System.out.println(inimigoAtacado.getNome()
                        + " derrotado. Voce ganhou 1 moeda.");
            }

            for (int i = 0; i < inimigos.length && jogador.getVida() > 0; i++) {
                if (inimigos[i] != null) {
                    // Todos os inimigos vivos contra-atacam no turno.
                    arena.atacar(inimigos[i], jogador);
                }
            }

            if (jogador.getVida() == 0) {
                break;
            }

            if (abates > 0 && abates % 5 == 0
                    && inimigoAtacado.getVida() == 0) {
                // A cada cinco abates, o jogador e os inimigos restantes evoluem.
                jogador.subirNivel();
                nivelInimigos++;
                for (int i = 0; i < inimigos.length; i++) {
                    if (inimigos[i] != null) {
                        inimigos[i].subirNivel();
                    }
                }
                System.out.println("\nVoce subiu para o nivel "
                        + jogador.getNivel() + "!");
                System.out.println("Os inimigos vivos e das proximas ondas "
                        + "agora estao no nivel " + nivelInimigos + ".");
                moedas = abrirLojaYumi(jogador, moedas, scanner);
            }

            if (ondaDerrotada(inimigos)) {
                System.out.println("\nOnda vencida!");
                inimigos = criarOnda(arena, nivelInimigos);
                anunciarOnda(jogador, nivelInimigos);
            }
        }

        if (jogador.getVida() == 0) {
            System.out.println("\nVoce foi derrotado.");
        }
        arena.relatorio(jogador, abates, moedas);
    }

    // Cria os tres inimigos da onda e registra cada um na arena.
    private static Inimigo[] criarOnda(Arena arena, int nivel) {
        Inimigo[] inimigos = new Inimigo[INIMIGOS_POR_ONDA];
        for (int i = 0; i < inimigos.length; i++) {
            inimigos[i] = Inimigo.criar(nivel);
            arena.cadastrar(inimigos[i]);
        }
        return inimigos;
    }

    // Da as boas-vindas ao jogador e anuncia os perigos da nova onda.
    private static void anunciarOnda(Personagem jogador, int nivel) {
        System.out.println("\n========================================");
        System.out.println("  BEM-VINDO A ARENA, " + jogador.getNome() + "!");
        System.out.println("  Uma nova onda de inimigos se aproxima.");
        System.out.println("  Prepare seu D20! Nivel da onda: " + nivel);
        System.out.println("========================================");
    }

    // Lista os inimigos vivos e seus dados para a escolha do alvo.
    private static void mostrarInimigos(Inimigo[] inimigos) {
        for (int i = 0; i < inimigos.length; i++) {
            if (inimigos[i] != null) {
                System.out.println((i + 1) + " - " + inimigos[i].getNome()
                        + " | Nivel " + inimigos[i].getNivel()
                        + " | Vida " + inimigos[i].getVida()
                        + " | Defesa " + inimigos[i].getDefesa());
            }
        }
    }

    // Informa se todos os inimigos da onda foram derrotados.
    private static boolean ondaDerrotada(Inimigo[] inimigos) {
        for (int i = 0; i < inimigos.length; i++) {
            if (inimigos[i] != null) {
                return false;
            }
        }
        return true;
    }

    // Permite comprar pocoes por duas moedas e recuperar metade da vida maxima.
    private static int abrirLojaYumi(
            Personagem jogador, int moedas, Scanner scanner) {
        int custoPocao = 2;
        int maximoCompras = moedas / custoPocao;

        System.out.println("\n===== LOJA DA YUMI =====");
        System.out.println("Pocao: recupera metade da vida maxima e custa "
                + custoPocao + " moedas.");
        System.out.println("Voce tem " + moedas
                + (moedas == 1 ? " moeda." : " moedas."));

        if (maximoCompras == 0) {
            int faltam = custoPocao - moedas;
            System.out.println("Falta" + (faltam == 1 ? " " : "m ")
                    + faltam + (faltam == 1 ? " moeda" : " moedas")
                    + " para comprar uma pocao.");
            return moedas;
        }
        if (jogador.getVida() == jogador.getVidaInicial()) {
            System.out.println("Sua vida ja esta cheia.");
            return moedas;
        }

        System.out.print("Quantas pocoes deseja comprar? (0 a "
                + maximoCompras + "): ");
        int quantidade = Integer.parseInt(scanner.nextLine());
        if (quantidade < 0 || quantidade > maximoCompras) {
            System.out.println("Quantidade invalida. Nenhuma compra realizada.");
            return moedas;
        }

        int vidaAntes = jogador.getVida();
        int curaPorPocao = jogador.getVidaInicial() / 2;
        jogador.curar(curaPorPocao * quantidade);
        int vidaRecuperada = jogador.getVida() - vidaAntes;
        int totalGasto = quantidade * custoPocao;

        System.out.println("Yumi recuperou " + vidaRecuperada
                + " pontos de vida.");
        System.out.println("Moedas restantes: " + (moedas - totalGasto));
        return moedas - totalGasto;
    }
}

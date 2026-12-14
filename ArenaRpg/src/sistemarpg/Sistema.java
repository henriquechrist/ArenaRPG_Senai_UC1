package sistemarpg;

import java.util.Scanner;

// Faz o cadastro inicial e conduz o jogo pelo console.
public class Sistema {
    private static final int INIMIGOS_POR_ONDA = 3;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Personagem jogador = cadastrarPersonagem(scanner);
        Arena arena = new Arena();
        iniciarBatalha(jogador, arena, scanner);
    }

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

    private static void iniciarBatalha(
            Personagem jogador, Arena arena, Scanner scanner) {
        int abates = 0;
        int moedas = 0;
        int nivelInimigos = 1;
        boolean continuar = true;
        Inimigo[] inimigos = criarOnda(arena, nivelInimigos);

        while (jogador.getVida() > 0 && continuar) {
            System.out.println("\n===== ONDA: 3 INIMIGOS =====");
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
                continuar = false;
                continue;
            }

            if (opcao == 2) {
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
                        + "moedas nem nivel.");
                System.out.println("A proxima onda sera nivel "
                        + nivelInimigos + ".");
                moedas = abrirLojaYumi(jogador, moedas, scanner);
                inimigos = criarOnda(arena, nivelInimigos);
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
                arena.remover(inimigoAtacado);
                inimigos[alvo] = null;
                abates++;
                moedas++;
                System.out.println(inimigoAtacado.getNome()
                        + " derrotado. Voce ganhou 1 moeda.");
            }

            for (int i = 0; i < inimigos.length && jogador.getVida() > 0; i++) {
                if (inimigos[i] != null) {
                    arena.atacar(inimigos[i], jogador);
                }
            }

            if (jogador.getVida() == 0) {
                break;
            }

            if (abates > 0 && abates % 5 == 0
                    && inimigoAtacado.getVida() == 0) {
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
                System.out.println("\nOnda vencida! Uma nova onda chegou.");
                inimigos = criarOnda(arena, nivelInimigos);
            }
        }

        if (jogador.getVida() == 0) {
            System.out.println("\nVoce foi derrotado.");
        }
        arena.relatorio(jogador, abates, moedas);
    }

    private static Inimigo[] criarOnda(Arena arena, int nivel) {
        Inimigo[] inimigos = new Inimigo[INIMIGOS_POR_ONDA];
        for (int i = 0; i < inimigos.length; i++) {
            inimigos[i] = Inimigo.criar(nivel);
            arena.cadastrar(inimigos[i]);
        }
        return inimigos;
    }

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

    private static boolean ondaDerrotada(Inimigo[] inimigos) {
        for (int i = 0; i < inimigos.length; i++) {
            if (inimigos[i] != null) {
                return false;
            }
        }
        return true;
    }

    private static int abrirLojaYumi(
            Personagem jogador, int moedas, Scanner scanner) {
        int custoPocao = 2;
        int maximoCompras = moedas / custoPocao;

        System.out.println("\n===== LOJA DA YUMI =====");
        System.out.println("Pocao: recupera metade da vida maxima e custa "
                + custoPocao + " moedas.");
        System.out.println("Voce tem " + moedas + " moedas.");

        if (maximoCompras == 0) {
            System.out.println("Voce precisa de 2 moedas para comprar uma pocao.");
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

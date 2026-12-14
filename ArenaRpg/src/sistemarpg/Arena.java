
package sistemarpg;

import java.util.Scanner;                           //arena rpgg
import java.util.Random;

public class Arena {

    private Personagem[] lugares;
    private int totalDano;
    private int guerreirosDerrotados;
    private int magosDerrotados;
    private int arqueirosDerrotados;
    private int barbarosDerrotados;

    private Random random;

    public Arena() {
        lugares = new Personagem[10];
        totalDano = 0;
        guerreirosDerrotados = 0;
        magosDerrotados = 0;
        arqueirosDerrotados = 0;
        barbarosDerrotados = 0;
        random = new Random();
    }

    // Rola um dado de 20 lados
    public int rolarDado() {
        return random.nextInt(20) + 1;
    }

    // Retorna o multiplicador baseado no resultado do dado
    private double calcularMultiplicador(int dado) {

        if (dado <= 10) {
            return 1.2;
        } else if (dado <= 19) {
            return 1.5;
        } else {
            return 2.0;
        }
    }

    // Cadastro de personagens
    public void cadastrar(Personagem personagem) {

        for (int i = 0; i < lugares.length; i++) {

            if (lugares[i] == null) {
                lugares[i] = personagem;

                System.out.println("\nPersonagem cadastrado com sucesso!");
                System.out.println(personagem);

                return;
            }
        }

        System.out.println("\nA arena está cheia!");
    }

    // Listagem dos personagens
    public void listar() {

        System.out.println("\n===== PERSONAGENS NA ARENA =====");

        boolean encontrou = false;

        for (int i = 0; i < lugares.length; i++) {

            if (lugares[i] != null) {
                System.out.println(lugares[i]);
                encontrou = true;
            }
        }

        if (!encontrou) {
            System.out.println("A arena está vazia!");
        }
    }

    // Busca linear pelo nome
    public Personagem buscar(String nome) {

        for (int i = 0; i < lugares.length; i++) {

            if (lugares[i] != null) {

                if (lugares[i].getNome().equalsIgnoreCase(nome)) {
                    return lugares[i];
                }
            }
        }

        return null;
    }

    // Remove personagem derrotado e contabiliza sua classe
    private void removerDerrotado(Personagem personagem) {

        for (int i = 0; i < lugares.length; i++) {

            if (lugares[i] == personagem) {

                if (personagem instanceof Guerreiro) {
                    guerreirosDerrotados++;
                } else if (personagem instanceof Mago) {
                    magosDerrotados++;
                } else if (personagem instanceof Arqueiro) {
                    arqueirosDerrotados++;
                } else if (personagem instanceof Barbaro) {
                    barbarosDerrotados++;
                }

                System.out.println("\n" + personagem.getNome()
                        + " foi derrotado!");

                lugares[i] = null;

                return;
            }
        }
    }

    // Sistema de ataque
    public void atacar(String nomeAtacante, String nomeAlvo) {

        Personagem atacante = buscar(nomeAtacante);
        Personagem alvo = buscar(nomeAlvo);

        if (atacante == null || alvo == null) {
            System.out.println("\nAtacante ou alvo não encontrado!");
            return;
        }

        if (atacante == alvo) {
            System.out.println("\nUm personagem não pode atacar a si mesmo!");
            return;
        }

        // Rolagem do dado
        int dado = rolarDado();

        double multiplicador = calcularMultiplicador(dado);

        System.out.println("\n===== RESULTADO DO ATAQUE =====");
        System.out.println("Dado D20: " + dado);

        if (dado <= 10) {
            System.out.println("Ataque fraco!");
        } else if (dado <= 19) {
            System.out.println("Ataque médio!");
        } else {
            System.out.println("ATAQUE CRÍTICO!");
        }

        // Cálculo do dano com polimorfismo
        int danoBase = atacante.calcularDano();

        int danoMultiplicado = (int) Math.round(
                danoBase * multiplicador
        );

        // Aplicação da defesa do alvo
        int danoFinal = danoMultiplicado - alvo.getDefesa();

        if (danoFinal < 1) {
            danoFinal = 1;
        }

        // Guarda a vida antes do ataque
        int vidaAntes = alvo.getVida();

        // Aplica o dano
        alvo.receberDano(danoFinal);

        // Calcula quanto de vida foi realmente perdido
        int vidaPerdida = vidaAntes - alvo.getVida();

        // Acumula somente o dano real
        totalDano += vidaPerdida;

        System.out.println("\nAtacante: " + atacante.getNome());
        System.out.println("Alvo: " + alvo.getNome());
        System.out.println("Dano base: " + danoBase);
        System.out.println("Multiplicador: " + multiplicador + "x");
        System.out.println("Defesa do alvo: " + alvo.getDefesa());
        System.out.println("Dano final: " + danoFinal);
        System.out.println("Vida perdida: " + vidaPerdida);
        System.out.println("Vida restante: " + alvo.getVida());

        // Verifica derrota
        if (alvo.getVida() == 0) {
            removerDerrotado(alvo);
        }
    }

    // Sistema de defesa
    public void defender(String nome) {

        Personagem personagem = buscar(nome);

        if (personagem == null) {
            System.out.println("\nPersonagem não encontrado!");
            return;
        }

        int dado = rolarDado();

        System.out.println("\n===== DEFESA =====");
        System.out.println("Dado D20: " + dado);
        System.out.println("Personagem: " + personagem.getNome());
        System.out.println("Defesa natural: " + personagem.getDefesa());

        System.out.println("\nA defesa é fixa e reduz automaticamente "
                + "o dano recebido nos ataques.");
    }

    // Sistema de cura
    public void curar(String nome) {

        Personagem personagem = buscar(nome);

        if (personagem == null) {
            System.out.println("\nPersonagem não encontrado!");
            return;
        }

        if (personagem.getVida() == personagem.getVidaInicial()) {
            System.out.println("\nEsse personagem já está com a vida cheia!");
            return;
        }

        // Rolagem do dado
        int dado = rolarDado();

        double multiplicador = calcularMultiplicador(dado);

        System.out.println("\n===== CURA =====");
        System.out.println("Dado D20: " + dado);

        if (dado <= 10) {
            System.out.println("Cura fraca!");
        } else if (dado <= 19) {
            System.out.println("Cura média!");
        } else {
            System.out.println("CURA CRÍTICA!");
        }

        // Cura baseada na vida atual
        int vidaAntes = personagem.getVida();

        int quantidadeCura = (int) Math.round(
                vidaAntes * multiplicador
        );

        personagem.curar(quantidadeCura);

        int vidaRecuperada = personagem.getVida() - vidaAntes;

        System.out.println("Personagem: " + personagem.getNome());
        System.out.println("Cura calculada: " + quantidadeCura);
        System.out.println("Vida recuperada: " + vidaRecuperada);
        System.out.println("Vida atual: " + personagem.getVida());
    }

    // Relatório da arena
    public void relatorio() {

        int personagensNaArena = 0;

        int guerreirosNaArena = 0;
        int magosNaArena = 0;
        int arqueirosNaArena = 0;
        int barbarosNaArena = 0;

        for (int i = 0; i < lugares.length; i++) {

            if (lugares[i] != null) {

                personagensNaArena++;

                if (lugares[i] instanceof Guerreiro) {
                    guerreirosNaArena++;
                } else if (lugares[i] instanceof Mago) {
                    magosNaArena++;
                } else if (lugares[i] instanceof Arqueiro) {
                    arqueirosNaArena++;
                } else if (lugares[i] instanceof Barbaro) {
                    barbarosNaArena++;
                }
            }
        }

        int totalDerrotados = guerreirosDerrotados
                + magosDerrotados
                + arqueirosDerrotados
                + barbarosDerrotados;

        System.out.println("\n========== RELATÓRIO DA ARENA ==========");

        System.out.println("\nPersonagens vivos: " + personagensNaArena);

        System.out.println("\nPersonagens derrotados: " + totalDerrotados);

        System.out.println("\n===== DERROTADOS POR CLASSE =====");
        System.out.println("Guerreiros: " + guerreirosDerrotados);
        System.out.println("Magos: " + magosDerrotados);
        System.out.println("Arqueiros: " + arqueirosDerrotados);
        System.out.println("Bárbaros: " + barbarosDerrotados);

        System.out.println("\n===== PERSONAGENS ATIVOS POR CLASSE =====");
        System.out.println("Guerreiros: " + guerreirosNaArena);
        System.out.println("Magos: " + magosNaArena);
        System.out.println("Arqueiros: " + arqueirosNaArena);
        System.out.println("Bárbaros: " + barbarosNaArena);

        System.out.println("\nDano total causado na batalha: " + totalDano);

        System.out.println("\n========================================");
    }

    // Menu de interação
    public void executarMenu(Scanner scanner) {

        int opcao;

        do {

            System.out.println("\n========== ARENA RPG ==========");
            System.out.println("1 - Cadastrar personagem");
            System.out.println("2 - Listar personagens");
            System.out.println("3 - Atacar");
            System.out.println("4 - Defender");
            System.out.println("5 - Curar");
            System.out.println("6 - Relatório");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            opcao = Integer.parseInt(scanner.nextLine());

            switch (opcao) {

                case 1:

                    System.out.print("Nome: ");
                    String nome = scanner.nextLine();

                    System.out.print("Nível: ");
                    int nivel = Integer.parseInt(scanner.nextLine());

                    System.out.println("\nEscolha a classe:");
                    System.out.println("1 - Guerreiro");
                    System.out.println("2 - Mago");
                    System.out.println("3 - Arqueiro");
                    System.out.println("4 - Bárbaro");

                    int classe = Integer.parseInt(scanner.nextLine());

                    System.out.print("Atributo próprio (1 a 10): ");
                    int atributo = Integer.parseInt(scanner.nextLine());

                    if (nivel <= 0 || atributo < 1 || atributo > 10) {
                        System.out.println("Nível ou atributo inválido!");
                        break;
                    }

                    Personagem personagem = null;

                    switch (classe) {

                        case 1:
                            personagem = new Guerreiro(nome, nivel, atributo);
                            break;

                        case 2:
                            personagem = new Mago(nome, nivel, atributo);
                            break;

                        case 3:
                            personagem = new Arqueiro(nome, nivel, atributo);
                            break;

                        case 4:
                            personagem = new Barbaro(nome, nivel, atributo);
                            break;

                        default:
                            System.out.println("Classe inválida!");
                            break;
                    }

                    if (personagem != null) {
                        cadastrar(personagem);
                    }

                    break;

                case 2:

                    listar();

                    break;

                case 3:

                    System.out.print("Nome do atacante: ");
                    String atacante = scanner.nextLine();

                    System.out.print("Nome do alvo: ");
                    String alvo = scanner.nextLine();

                    atacar(atacante, alvo);

                    break;

                case 4:

                    System.out.print("Nome do personagem: ");
                    String defensor = scanner.nextLine();

                    defender(defensor);

                    break;

                case 5:

                    System.out.print("Nome do personagem: ");
                    String curado = scanner.nextLine();

                    curar(curado);

                    break;

                case 6:

                    relatorio();

                    break;

                case 0:

                    System.out.println("\nSaindo da arena...");

                    break;

                default:

                    System.out.println("\nOpção inválida!");

                    break;
            }

        } while (opcao != 0);
    }
}

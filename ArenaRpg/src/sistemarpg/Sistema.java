package sistemarpg;

import java.util.Scanner;

public class Sistema {

    public static void main(String[] args) {
        Arena arena = new Arena();
        Scanner scanner = new Scanner(System.in);
        executarMenu(arena, scanner);
    }

    private static void executarMenu(Arena arena, Scanner scanner) {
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
                    cadastrarPersonagem(arena, scanner);
                    break;
                case 2:
                    arena.listar();
                    break;
                case 3:
                    System.out.print("Nome do atacante: ");
                    String atacante = scanner.nextLine();
                    System.out.print("Nome do alvo: ");
                    String alvo = scanner.nextLine();
                    arena.atacar(atacante, alvo);
                    break;
                case 4:
                    System.out.print("Nome do personagem: ");
                    arena.defender(scanner.nextLine());
                    break;
                case 5:
                    System.out.print("Nome do personagem: ");
                    arena.curar(scanner.nextLine());
                    break;
                case 6:
                    arena.relatorio();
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

    private static void cadastrarPersonagem(Arena arena, Scanner scanner) {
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
            return;
        }

        Personagem personagem;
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
                return;
        }

        arena.cadastrar(personagem);
    }
}

package br.edu.ifpb.biblioteca.ui;

import br.edu.ifpb.biblioteca.exception.DadosException;
import br.edu.ifpb.biblioteca.exception.RegraNegocioException;
import br.edu.ifpb.biblioteca.model.Emprestimo;
import br.edu.ifpb.biblioteca.model.Livro;
import br.edu.ifpb.biblioteca.model.LivroRanking;
import br.edu.ifpb.biblioteca.model.TipoUsuario;
import br.edu.ifpb.biblioteca.model.Usuario;
import br.edu.ifpb.biblioteca.service.CatalogoService;
import br.edu.ifpb.biblioteca.service.EmprestimoService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Menu {

    private final CatalogoService catalogo;
    private final EmprestimoService emprestimos;
    private final Scanner scanner = new Scanner(System.in);

    public Menu(CatalogoService catalogo, EmprestimoService emprestimos) {
        this.catalogo = catalogo;
        this.emprestimos = emprestimos;
    }

    public void iniciar() {
        int opcao;
        do {
            exibirOpcoes();
            opcao = lerInteiro("Escolha uma opção: ");
            try {
                executar(opcao);
            } catch (RegraNegocioException e) {
                System.out.println("[!] " + e.getMessage());
            } catch (DadosException e) {
                System.out.println("[erro] " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private void exibirOpcoes() {
        System.out.println("""

                ===== BIBLIOTECA =====
                1 - Cadastrar livro
                2 - Listar livros
                3 - Buscar livro por título
                4 - Cadastrar usuário
                5 - Listar usuários
                6 - Realizar empréstimo
                7 - Registrar devolução
                8 - Empréstimos ativos
                9 - Empréstimos atrasados
                10 - Livros mais emprestados
                0 - Sair""");
    }

    private void executar(int opcao) {
        switch (opcao) {
            case 1 -> cadastrarLivro();
            case 2 -> imprimir(catalogo.listarLivros());
            case 3 -> imprimir(catalogo.buscarLivros(lerTexto("Título: ")));
            case 4 -> cadastrarUsuario();
            case 5 -> imprimir(catalogo.listarUsuarios());
            case 6 -> realizarEmprestimo();
            case 7 -> registrarDevolucao();
            case 8 -> imprimir(emprestimos.listarAtivos());
            case 9 -> imprimir(emprestimos.listarAtrasados());
            case 10 -> exibirRanking();
            case 0 -> System.out.println("Até mais!");
            default -> System.out.println("Opção inválida.");
        }
    }

    private void cadastrarLivro() {
        String titulo = lerTexto("Título: ");
        String autor = lerTexto("Autor: ");
        String isbn = lerTexto("ISBN (opcional): ");
        int ano = lerInteiro("Ano de publicação: ");
        int quantidade = lerInteiro("Quantidade de exemplares: ");
        Livro livro = catalogo.cadastrarLivro(titulo, autor, isbn.isBlank() ? null : isbn, ano, quantidade);
        System.out.println("Livro cadastrado: " + livro);
    }

    private void cadastrarUsuario() {
        String nome = lerTexto("Nome: ");
        String matricula = lerTexto("Matrícula: ");
        String email = lerTexto("E-mail: ");
        int tipo = lerInteiro("Tipo (1 - Aluno, 2 - Professor): ");
        TipoUsuario tipoUsuario = tipo == 2 ? TipoUsuario.PROFESSOR : TipoUsuario.ALUNO;
        Usuario usuario = catalogo.cadastrarUsuario(tipoUsuario, nome, matricula, email);
        System.out.println("Usuário cadastrado: " + usuario);
    }

    private void realizarEmprestimo() {
        long usuarioId = lerInteiro("ID do usuário: ");
        long livroId = lerInteiro("ID do livro: ");
        Emprestimo emprestimo = emprestimos.emprestar(usuarioId, livroId);
        System.out.println("Empréstimo realizado! Devolver até " + emprestimo.getDataPrevista());
    }

    private void registrarDevolucao() {
        long emprestimoId = lerInteiro("ID do empréstimo: ");
        BigDecimal multa = emprestimos.devolver(emprestimoId);
        if (multa.signum() > 0) {
            System.out.printf("Devolução registrada com atraso. Multa: R$ %.2f%n", multa);
        } else {
            System.out.println("Devolução registrada no prazo.");
        }
    }

    private void exibirRanking() {
        List<LivroRanking> ranking = emprestimos.livrosMaisEmprestados(5);
        if (ranking.isEmpty()) {
            System.out.println("Nenhum empréstimo registrado ainda.");
            return;
        }
        int posicao = 1;
        for (LivroRanking item : ranking) {
            System.out.printf("%dº %s (%s) - %d empréstimo(s)%n",
                    posicao++, item.titulo(), item.autor(), item.totalEmprestimos());
        }
    }

    private void imprimir(List<?> itens) {
        if (itens.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
        } else {
            itens.forEach(System.out::println);
        }
    }

    private String lerTexto(String rotulo) {
        System.out.print(rotulo);
        return scanner.nextLine().trim();
    }

    private int lerInteiro(String rotulo) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(rotulo));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }
}

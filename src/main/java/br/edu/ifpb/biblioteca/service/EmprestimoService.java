package br.edu.ifpb.biblioteca.service;

import br.edu.ifpb.biblioteca.dao.EmprestimoDAO;
import br.edu.ifpb.biblioteca.dao.LivroDAO;
import br.edu.ifpb.biblioteca.dao.Transacao;
import br.edu.ifpb.biblioteca.dao.UsuarioDAO;
import br.edu.ifpb.biblioteca.exception.RegraNegocioException;
import br.edu.ifpb.biblioteca.model.Emprestimo;
import br.edu.ifpb.biblioteca.model.Livro;
import br.edu.ifpb.biblioteca.model.LivroRanking;
import br.edu.ifpb.biblioteca.model.Usuario;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class EmprestimoService {

    private final Transacao transacao;
    // Recebo o Clock por parâmetro para conseguir testar datas sem depender do dia de hoje
    private final Clock clock;

    public EmprestimoService(Transacao transacao, Clock clock) {
        this.transacao = transacao;
        this.clock = clock;
    }

    public Emprestimo emprestar(long usuarioId, long livroId) {
        LocalDate hoje = LocalDate.now(clock);

        return transacao.executar(conn -> {
            UsuarioDAO usuarioDAO = new UsuarioDAO(conn);
            LivroDAO livroDAO = new LivroDAO(conn);
            EmprestimoDAO emprestimoDAO = new EmprestimoDAO(conn);

            Usuario usuario = usuarioDAO.buscarPorId(usuarioId)
                    .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
            Livro livro = livroDAO.buscarPorId(livroId)
                    .orElseThrow(() -> new RegraNegocioException("Livro não encontrado."));

            if (!livro.isDisponivel()) {
                throw new RegraNegocioException("Não há exemplares disponíveis de \"" + livro.getTitulo() + "\".");
            }
            if (emprestimoDAO.possuiAtraso(usuarioId, hoje)) {
                throw new RegraNegocioException("Usuário possui empréstimo em atraso. Regularize antes de pegar outro livro.");
            }
            int ativos = emprestimoDAO.contarAtivosPorUsuario(usuarioId);
            if (ativos >= usuario.getLimiteEmprestimos()) {
                throw new RegraNegocioException("Limite de " + usuario.getLimiteEmprestimos()
                        + " empréstimos atingido para " + usuario.getTipo() + ".");
            }

            Emprestimo emprestimo = emprestimoDAO.inserir(Emprestimo.novo(usuario, livro, hoje));
            if (!livroDAO.alterarDisponibilidade(livroId, -1)) {
                // outro empréstimo pegou o último exemplar entre a consulta e o update
                throw new RegraNegocioException("O último exemplar acabou de ser emprestado.");
            }
            return emprestimo;
        });
    }

    /** Registra a devolução e retorna o valor da multa (zero se estiver no prazo). */
    public BigDecimal devolver(long emprestimoId) {
        LocalDate hoje = LocalDate.now(clock);

        return transacao.executar(conn -> {
            EmprestimoDAO emprestimoDAO = new EmprestimoDAO(conn);
            Emprestimo emprestimo = emprestimoDAO.buscarPorId(emprestimoId)
                    .orElseThrow(() -> new RegraNegocioException("Empréstimo não encontrado."));

            if (emprestimo.isDevolvido()) {
                throw new RegraNegocioException("Este empréstimo já foi devolvido.");
            }

            BigDecimal multa = emprestimo.calcularMulta(hoje);
            emprestimoDAO.registrarDevolucao(emprestimoId, hoje, multa);
            new LivroDAO(conn).alterarDisponibilidade(emprestimo.getLivro().getId(), +1);
            return multa;
        });
    }

    public List<Emprestimo> listarAtivos() {
        return transacao.executar(conn -> new EmprestimoDAO(conn).listarAtivos());
    }

    public List<Emprestimo> listarAtrasados() {
        LocalDate hoje = LocalDate.now(clock);
        return transacao.executar(conn -> new EmprestimoDAO(conn).listarAtrasados(hoje));
    }

    public List<LivroRanking> livrosMaisEmprestados(int limite) {
        return transacao.executar(conn -> new EmprestimoDAO(conn).rankingMaisEmprestados(limite));
    }
}

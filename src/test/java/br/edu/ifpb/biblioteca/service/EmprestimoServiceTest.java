package br.edu.ifpb.biblioteca.service;

import br.edu.ifpb.biblioteca.dao.Transacao;
import br.edu.ifpb.biblioteca.exception.RegraNegocioException;
import br.edu.ifpb.biblioteca.model.Emprestimo;
import br.edu.ifpb.biblioteca.model.Livro;
import br.edu.ifpb.biblioteca.model.LivroRanking;
import br.edu.ifpb.biblioteca.model.TipoUsuario;
import br.edu.ifpb.biblioteca.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmprestimoServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 3, 10);

    private Transacao transacao;
    private CatalogoService catalogo;
    private EmprestimoService service;

    private Usuario aluno;
    private Livro livro;

    @BeforeEach
    void setUp() {
        transacao = new Transacao(BancoDeTeste.criar());
        catalogo = new CatalogoService(transacao);
        service = servicoNaData(HOJE);

        aluno = catalogo.cadastrarUsuario(TipoUsuario.ALUNO, "Maria Lima", "2023001", "maria@email.com");
        livro = catalogo.cadastrarLivro("Código Limpo", "Robert C. Martin", "9788576082675", 2009, 2);
    }

    private EmprestimoService servicoNaData(LocalDate data) {
        Clock clock = Clock.fixed(data.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        return new EmprestimoService(transacao, clock);
    }

    private int disponiveis(long livroId) {
        return catalogo.listarLivros().stream()
                .filter(l -> l.getId() == livroId)
                .findFirst().orElseThrow()
                .getQuantidadeDisponivel();
    }

    @Test
    void emprestimoDiminuiQuantidadeDisponivel() {
        Emprestimo emprestimo = service.emprestar(aluno.getId(), livro.getId());

        assertEquals(HOJE.plusDays(7), emprestimo.getDataPrevista());
        assertEquals(1, disponiveis(livro.getId()));
    }

    @Test
    void naoEmprestaLivroSemExemplarDisponivel() {
        Usuario outro = catalogo.cadastrarUsuario(TipoUsuario.ALUNO, "João", "2023002", null);
        Usuario terceiro = catalogo.cadastrarUsuario(TipoUsuario.ALUNO, "Ana", "2023003", null);
        service.emprestar(aluno.getId(), livro.getId());
        service.emprestar(outro.getId(), livro.getId());

        assertThrows(RegraNegocioException.class, () -> service.emprestar(terceiro.getId(), livro.getId()));
        assertEquals(0, disponiveis(livro.getId()));
    }

    @Test
    void alunoNaoPassaDoLimiteDeTresEmprestimos() {
        for (int i = 1; i <= 3; i++) {
            Livro outro = catalogo.cadastrarLivro("Livro " + i, "Autor", null, 2020, 1);
            service.emprestar(aluno.getId(), outro.getId());
        }

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.emprestar(aluno.getId(), livro.getId()));
        assertTrue(erro.getMessage().contains("Limite"));
    }

    @Test
    void usuarioComAtrasoNaoPodePegarOutroLivro() {
        Livro outro = catalogo.cadastrarLivro("Entendendo Algoritmos", "Aditya Bhargava", null, 2017, 1);
        service.emprestar(aluno.getId(), livro.getId());

        EmprestimoService dezDiasDepois = servicoNaData(HOJE.plusDays(10));

        assertThrows(RegraNegocioException.class, () -> dezDiasDepois.emprestar(aluno.getId(), outro.getId()));
    }

    @Test
    void devolucaoComAtrasoGeraMultaEDevolveExemplar() {
        Emprestimo emprestimo = service.emprestar(aluno.getId(), livro.getId());

        BigDecimal multa = servicoNaData(HOJE.plusDays(10)).devolver(emprestimo.getId());

        assertEquals(new BigDecimal("3.00"), multa);
        assertEquals(2, disponiveis(livro.getId()));
        assertTrue(service.listarAtivos().isEmpty());
    }

    @Test
    void naoDevolveDuasVezes() {
        Emprestimo emprestimo = service.emprestar(aluno.getId(), livro.getId());
        service.devolver(emprestimo.getId());

        assertThrows(RegraNegocioException.class, () -> service.devolver(emprestimo.getId()));
    }

    @Test
    void listaEmprestimosAtrasados() {
        service.emprestar(aluno.getId(), livro.getId());

        assertTrue(service.listarAtrasados().isEmpty());
        assertEquals(1, servicoNaData(HOJE.plusDays(8)).listarAtrasados().size());
    }

    @Test
    void rankingOrdenaPorQuantidadeDeEmprestimos() {
        Livro menosPopular = catalogo.cadastrarLivro("Engenharia de Software", "Ian Sommerville", null, 2018, 1);
        Usuario outro = catalogo.cadastrarUsuario(TipoUsuario.PROFESSOR, "Carlos", "P1001", null);

        service.emprestar(aluno.getId(), livro.getId());
        service.emprestar(outro.getId(), livro.getId());
        service.emprestar(outro.getId(), menosPopular.getId());

        List<LivroRanking> ranking = service.livrosMaisEmprestados(5);

        assertEquals("Código Limpo", ranking.get(0).titulo());
        assertEquals(2, ranking.get(0).totalEmprestimos());
        assertEquals(1, ranking.get(1).totalEmprestimos());
    }

    @Test
    void naoPermiteMatriculaDuplicada() {
        assertThrows(RegraNegocioException.class,
                () -> catalogo.cadastrarUsuario(TipoUsuario.ALUNO, "Outra Maria", "2023001", null));
    }
}

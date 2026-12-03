package br.edu.ifpb.biblioteca.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmprestimoTest {

    private final LocalDate hoje = LocalDate.of(2026, 3, 10);
    private final Livro livro = new Livro(1L, "Código Limpo", "Robert C. Martin", null, 2009, 2, 2);

    @Test
    void prazoDoAlunoEhSeteDias() {
        Emprestimo emprestimo = Emprestimo.novo(new Aluno(1L, "Maria", "123", null), livro, hoje);
        assertEquals(LocalDate.of(2026, 3, 17), emprestimo.getDataPrevista());
    }

    @Test
    void prazoDoProfessorEhQuinzeDias() {
        Emprestimo emprestimo = Emprestimo.novo(new Professor(2L, "Carlos", "P1", null), livro, hoje);
        assertEquals(LocalDate.of(2026, 3, 25), emprestimo.getDataPrevista());
    }

    @Test
    void naoCobraMultaQuandoDevolveNoPrazo() {
        Emprestimo emprestimo = Emprestimo.novo(new Aluno(1L, "Maria", "123", null), livro, hoje);
        assertEquals(BigDecimal.ZERO.setScale(2), emprestimo.calcularMulta(hoje.plusDays(7)));
    }

    @Test
    void cobraUmRealPorDiaDeAtraso() {
        Emprestimo emprestimo = Emprestimo.novo(new Aluno(1L, "Maria", "123", null), livro, hoje);
        assertEquals(new BigDecimal("3.00"), emprestimo.calcularMulta(hoje.plusDays(10)));
    }

    @Test
    void identificaEmprestimoAtrasado() {
        Emprestimo emprestimo = Emprestimo.novo(new Aluno(1L, "Maria", "123", null), livro, hoje);
        assertFalse(emprestimo.isAtrasado(hoje.plusDays(7)));
        assertTrue(emprestimo.isAtrasado(hoje.plusDays(8)));
    }
}

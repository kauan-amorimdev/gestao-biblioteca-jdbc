package br.edu.ifpb.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo {

    public static final BigDecimal MULTA_POR_DIA = new BigDecimal("1.00");

    private Long id;
    private Usuario usuario;
    private Livro livro;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevista;
    private LocalDate dataDevolucao;
    private BigDecimal multa = BigDecimal.ZERO;

    public Emprestimo(Long id, Usuario usuario, Livro livro, LocalDate dataEmprestimo,
                      LocalDate dataPrevista, LocalDate dataDevolucao, BigDecimal multa) {
        this.id = id;
        this.usuario = usuario;
        this.livro = livro;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevista = dataPrevista;
        this.dataDevolucao = dataDevolucao;
        this.multa = multa;
    }

    /** O prazo de devolução depende do tipo de usuário. */
    public static Emprestimo novo(Usuario usuario, Livro livro, LocalDate hoje) {
        return new Emprestimo(null, usuario, livro, hoje,
                hoje.plusDays(usuario.getPrazoDias()), null, BigDecimal.ZERO);
    }

    public boolean isDevolvido() {
        return dataDevolucao != null;
    }

    public boolean isAtrasado(LocalDate hoje) {
        return !isDevolvido() && hoje.isAfter(dataPrevista);
    }

    public long diasDeAtraso(LocalDate dataReferencia) {
        long dias = ChronoUnit.DAYS.between(dataPrevista, dataReferencia);
        return Math.max(dias, 0);
    }

    public BigDecimal calcularMulta(LocalDate dataDevolucao) {
        return MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasDeAtraso(dataDevolucao)));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Livro getLivro() {
        return livro;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public BigDecimal getMulta() {
        return multa;
    }

    @Override
    public String toString() {
        String status = isDevolvido() ? "devolvido em " + dataDevolucao : "devolver até " + dataPrevista;
        return String.format("#%d %s -> %s (%s)", id, livro.getTitulo(), usuario.getNome(), status);
    }
}

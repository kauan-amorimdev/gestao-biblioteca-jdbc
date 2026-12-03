package br.edu.ifpb.biblioteca.model;

public class Livro {

    private Long id;
    private String titulo;
    private String autor;
    private String isbn;
    private Integer anoPublicacao;
    private int quantidadeTotal;
    private int quantidadeDisponivel;

    public Livro(Long id, String titulo, String autor, String isbn, Integer anoPublicacao,
                 int quantidadeTotal, int quantidadeDisponivel) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.anoPublicacao = anoPublicacao;
        this.quantidadeTotal = quantidadeTotal;
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    public static Livro novo(String titulo, String autor, String isbn, Integer anoPublicacao, int quantidade) {
        return new Livro(null, titulo, autor, isbn, anoPublicacao, quantidade, quantidade);
    }

    public boolean isDisponivel() {
        return quantidadeDisponivel > 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public Integer getAnoPublicacao() {
        return anoPublicacao;
    }

    public int getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    @Override
    public String toString() {
        return String.format("#%d %s - %s (%d/%d disponíveis)",
                id, titulo, autor, quantidadeDisponivel, quantidadeTotal);
    }
}

package br.edu.ifpb.biblioteca.model;

/**
 * Cada tipo de usuário tem regras próprias de empréstimo,
 * então as subclasses definem o limite e o prazo.
 */
public abstract class Usuario {

    private Long id;
    private String nome;
    private String matricula;
    private String email;

    protected Usuario(Long id, String nome, String matricula, String email) {
        this.id = id;
        this.nome = nome;
        this.matricula = matricula;
        this.email = email;
    }

    public abstract TipoUsuario getTipo();

    public abstract int getLimiteEmprestimos();

    public abstract int getPrazoDias();

    public static Usuario criar(TipoUsuario tipo, Long id, String nome, String matricula, String email) {
        return switch (tipo) {
            case ALUNO -> new Aluno(id, nome, matricula, email);
            case PROFESSOR -> new Professor(id, nome, matricula, email);
        };
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return String.format("#%d %s (%s) - %s", id, nome, matricula, getTipo());
    }
}

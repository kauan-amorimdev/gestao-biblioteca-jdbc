package br.edu.ifpb.biblioteca.model;

public class Professor extends Usuario {

    public Professor(Long id, String nome, String matricula, String email) {
        super(id, nome, matricula, email);
    }

    @Override
    public TipoUsuario getTipo() {
        return TipoUsuario.PROFESSOR;
    }

    @Override
    public int getLimiteEmprestimos() {
        return 5;
    }

    @Override
    public int getPrazoDias() {
        return 15;
    }
}

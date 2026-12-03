package br.edu.ifpb.biblioteca.model;

public class Aluno extends Usuario {

    public Aluno(Long id, String nome, String matricula, String email) {
        super(id, nome, matricula, email);
    }

    @Override
    public TipoUsuario getTipo() {
        return TipoUsuario.ALUNO;
    }

    @Override
    public int getLimiteEmprestimos() {
        return 3;
    }

    @Override
    public int getPrazoDias() {
        return 7;
    }
}

package br.edu.ifpb.biblioteca.service;

import br.edu.ifpb.biblioteca.dao.LivroDAO;
import br.edu.ifpb.biblioteca.dao.Transacao;
import br.edu.ifpb.biblioteca.dao.UsuarioDAO;
import br.edu.ifpb.biblioteca.exception.RegraNegocioException;
import br.edu.ifpb.biblioteca.model.Livro;
import br.edu.ifpb.biblioteca.model.TipoUsuario;
import br.edu.ifpb.biblioteca.model.Usuario;

import java.util.List;

public class CatalogoService {

    private final Transacao transacao;

    public CatalogoService(Transacao transacao) {
        this.transacao = transacao;
    }

    public Livro cadastrarLivro(String titulo, String autor, String isbn, Integer ano, int quantidade) {
        if (titulo == null || titulo.isBlank() || autor == null || autor.isBlank()) {
            throw new RegraNegocioException("Título e autor são obrigatórios.");
        }
        if (quantidade <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }
        Livro livro = Livro.novo(titulo.trim(), autor.trim(), isbn, ano, quantidade);
        return transacao.executar(conn -> new LivroDAO(conn).inserir(livro));
    }

    public Usuario cadastrarUsuario(TipoUsuario tipo, String nome, String matricula, String email) {
        if (nome == null || nome.isBlank() || matricula == null || matricula.isBlank()) {
            throw new RegraNegocioException("Nome e matrícula são obrigatórios.");
        }
        return transacao.executar(conn -> {
            UsuarioDAO dao = new UsuarioDAO(conn);
            if (dao.buscarPorMatricula(matricula).isPresent()) {
                throw new RegraNegocioException("Já existe um usuário com a matrícula " + matricula + ".");
            }
            return dao.inserir(Usuario.criar(tipo, null, nome.trim(), matricula.trim(), email));
        });
    }

    public List<Livro> listarLivros() {
        return transacao.executar(conn -> new LivroDAO(conn).listar());
    }

    public List<Livro> buscarLivros(String titulo) {
        return transacao.executar(conn -> new LivroDAO(conn).buscarPorTitulo(titulo));
    }

    public List<Usuario> listarUsuarios() {
        return transacao.executar(conn -> new UsuarioDAO(conn).listar());
    }
}

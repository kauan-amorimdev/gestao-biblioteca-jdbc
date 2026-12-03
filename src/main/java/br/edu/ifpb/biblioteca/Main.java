package br.edu.ifpb.biblioteca;

import br.edu.ifpb.biblioteca.dao.ConnectionFactory;
import br.edu.ifpb.biblioteca.dao.Transacao;
import br.edu.ifpb.biblioteca.service.CatalogoService;
import br.edu.ifpb.biblioteca.service.EmprestimoService;
import br.edu.ifpb.biblioteca.ui.Menu;

import java.time.Clock;

public class Main {

    public static void main(String[] args) {
        Transacao transacao = new Transacao(ConnectionFactory.fromEnv());
        CatalogoService catalogo = new CatalogoService(transacao);
        EmprestimoService emprestimos = new EmprestimoService(transacao, Clock.systemDefaultZone());

        new Menu(catalogo, emprestimos).iniciar();
    }
}

package br.edu.ifpb.biblioteca.exception;

/** Envolve SQLException para não espalhar exceção checada pelas camadas de cima. */
public class DadosException extends RuntimeException {

    public DadosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}

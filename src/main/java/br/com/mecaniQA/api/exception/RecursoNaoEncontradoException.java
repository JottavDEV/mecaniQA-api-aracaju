package br.com.mecaniQA.api.exception;

// Base das exceções de recurso não encontrado: HTTP 404.
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}

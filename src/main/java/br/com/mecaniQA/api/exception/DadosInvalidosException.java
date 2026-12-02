package br.com.mecaniQA.api.exception;

// Violação de regra de negócio ou dado inválido: HTTP 400.
public class DadosInvalidosException extends RuntimeException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}

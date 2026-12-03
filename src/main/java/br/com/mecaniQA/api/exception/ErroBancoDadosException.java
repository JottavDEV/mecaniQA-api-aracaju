package br.com.mecaniQA.api.exception;

// Exceção de persistência tratada centralmente pelo GlobalExceptionHandler.
public class ErroBancoDadosException extends RuntimeException {

    public ErroBancoDadosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}

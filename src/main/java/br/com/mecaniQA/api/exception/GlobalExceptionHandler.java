package br.com.mecaniQA.api.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public record ErroAPI(Instant timestamp, int status, String erro, String mensagem, String caminho) {}

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroAPI> naoEncontrado(RecursoNaoEncontradoException e, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<ErroAPI> dadosInvalidos(DadosInvalidosException e, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroAPI> validacao(MethodArgumentNotValidException e, HttpServletRequest request) {
        String mensagem = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .distinct().collect(Collectors.joining("; "));
        return resposta(HttpStatus.BAD_REQUEST, mensagem.isBlank() ? "Dados inválidos" : mensagem, request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            ConstraintViolationException.class})
    public ResponseEntity<ErroAPI> requisicaoInvalida(Exception e, HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "Requisição inválida: verifique os campos e seus tipos", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroAPI> integridade(DataIntegrityViolationException e, HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT, "A operação viola uma restrição de integridade do banco de dados", request);
    }

    @ExceptionHandler({ErroBancoDadosException.class, DataAccessException.class, TransactionException.class})
    public ResponseEntity<ErroAPI> banco(Exception e, HttpServletRequest request) {
        LOGGER.error("Falha de persistência", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível concluir a operação no banco de dados", request);
    }

    private ResponseEntity<ErroAPI> resposta(HttpStatus status, String mensagem, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErroAPI(Instant.now(), status.value(),
                status.getReasonPhrase(), mensagem, request.getRequestURI()));
    }
}

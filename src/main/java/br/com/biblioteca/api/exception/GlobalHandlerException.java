package br.com.biblioteca.api.exception;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalHandlerException {

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<String> livroJaEmprestado (RegraDeNegocioException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());

    }


}

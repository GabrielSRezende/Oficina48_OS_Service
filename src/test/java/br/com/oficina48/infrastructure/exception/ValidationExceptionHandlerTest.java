package br.com.oficina48.infrastructure.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidationExceptionHandlerTest {

    private final ValidationExceptionHandler handler = new ValidationExceptionHandler();

    @Test
    void deveTratarEntityNotFoundException() {
        EntityNotFoundException ex = new EntityNotFoundException("Entidade nao encontrada");
        ResponseEntity<ErrorResponse> response = handler.handleEntityNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Entidade nao encontrada", response.getBody().message());
        assertEquals(404, response.getBody().status());
    }

    @Test
    void deveTratarEntityAlreadyExistsException() {
        EntityAlreadyExistsException ex = new EntityAlreadyExistsException("Entidade %s ja existe", "Cliente");
        ResponseEntity<ErrorResponse> response = handler.handleEntityAlreadyExists(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Entidade Cliente ja existe", response.getBody().message());
        assertEquals(409, response.getBody().status());
    }

    @Test
    void deveTratarInvalidFieldException() {
        InvalidFieldException ex = new InvalidFieldException("nome", "Campo invalido");
        ResponseEntity<ErrorResponse> response = handler.handleInvalidField(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Erro no campo 'nome': Campo invalido", response.getBody().message());
        assertEquals(400, response.getBody().status());
    }

    @Test
    void deveTratarBusinessException() {
        BusinessException ex = new BusinessException("Erro de negocio");
        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Erro de negocio", response.getBody().message());
        assertEquals(400, response.getBody().status());
    }

    @Test
    void deveTratarMethodArgumentNotValidException() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("object", "nome", "nao pode ser nulo");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(List.of(fieldError));

        Map<String, String> errors = handler.handleValidationExceptions(ex);

        assertEquals(1, errors.size());
        assertEquals("nao pode ser nulo", errors.get("nome"));
    }
}

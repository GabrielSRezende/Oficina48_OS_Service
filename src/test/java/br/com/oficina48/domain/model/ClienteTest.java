package br.com.oficina48.domain.model;

import br.com.oficina48.infrastructure.exception.InvalidFieldException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.Month;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    @Test
    void deveCriarClienteComDocumentoValido() {
        String documentoValido = "12345678909";

        Cliente cliente = new Cliente(
                "João da Silva",
                documentoValido,
                "11999999999"
        );

        assertNotNull(cliente);
        assertEquals("João da Silva", cliente.getNome());
        assertEquals(documentoValido, cliente.getDocumento());
        assertEquals("11999999999", cliente.getTelefone());
        assertNotNull(cliente.getDataCadastro());
    }

    @Test
    void deveLancarExcecaoQuandoDocumentoForInvalido() {
        String documentoInvalido = "123";

        InvalidFieldException exception = assertThrows(
                InvalidFieldException.class,
                () -> new Cliente("Maria", documentoInvalido, "11888888888")
        );

        assertEquals("Documento", exception.getCampo());
    }

    @Test
    void devePermitirAlterarDocumentoValido() {
        Cliente cliente = new Cliente();
        String documentoValido = "12345678909";

        cliente.setDocumento(documentoValido);

        assertEquals(documentoValido, cliente.getDocumento());
    }

    @Test
    void deveLancarExcecaoAoAlterarDocumentoInvalido() {
        Cliente cliente = new Cliente();

        assertThrows(
                InvalidFieldException.class,
                () -> cliente.setDocumento("abc")
        );
    }

    @Test
    void deveSetarUsuarioCorretamente() {
        Cliente cliente = new Cliente();
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        cliente.setUsuario(usuario);

        assertNotNull(cliente.getUsuario());
        assertEquals(1L, cliente.getUsuario().getId());
    }

    @Test
    void devePermitirSetarDataCadastroManual() {
        Cliente cliente = new Cliente();
        LocalDateTime data = LocalDateTime.of(2025, Month.JANUARY, 1, 10, 0);

        cliente.setDataCadastro(data);

        assertEquals(data, cliente.getDataCadastro());
    }
}

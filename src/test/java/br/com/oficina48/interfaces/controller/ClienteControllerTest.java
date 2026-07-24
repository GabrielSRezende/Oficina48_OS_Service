package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.ClienteRequest;
import br.com.oficina48.application.dto.ClienteResponse;
import br.com.oficina48.application.usecase.cliente.*;
import br.com.oficina48.domain.model.Cliente;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClienteControllerTest {

    private Cliente criarClienteMock() {
        Cliente cliente = new Cliente("Maria Silva", "52998224725", "11999999999", 10L);
        cliente.setId(1L);
        return cliente;
    }

    @Test
    void deveCriarCliente() {
        AtualizarClienteUseCase atualizar = mock(AtualizarClienteUseCase.class);
        BuscarClientePorDocumentoUseCase buscarDoc = mock(BuscarClientePorDocumentoUseCase.class);
        BuscarClientePorIdUseCase buscarId = mock(BuscarClientePorIdUseCase.class);
        CriarClienteUseCase criar = mock(CriarClienteUseCase.class);
        DeletarClienteUseCase deletar = mock(DeletarClienteUseCase.class);
        ListarClientesUseCase listar = mock(ListarClientesUseCase.class);
        ClienteController controller = new ClienteController(atualizar, buscarDoc, buscarId, criar, deletar, listar);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/clientes");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        Cliente cliente = criarClienteMock();
        when(criar.executar(any())).thenReturn(cliente);

        ClienteRequest clienteReq = new ClienteRequest("Maria Silva", "52998224725", "11999999999", 10L);
        ResponseEntity<ClienteResponse> response = controller.criar(clienteReq);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Maria Silva", response.getBody().nome());
    }

    @Test
    void deveListarClientes() {
        AtualizarClienteUseCase atualizar = mock(AtualizarClienteUseCase.class);
        BuscarClientePorDocumentoUseCase buscarDoc = mock(BuscarClientePorDocumentoUseCase.class);
        BuscarClientePorIdUseCase buscarId = mock(BuscarClientePorIdUseCase.class);
        CriarClienteUseCase criar = mock(CriarClienteUseCase.class);
        DeletarClienteUseCase deletar = mock(DeletarClienteUseCase.class);
        ListarClientesUseCase listar = mock(ListarClientesUseCase.class);
        ClienteController controller = new ClienteController(atualizar, buscarDoc, buscarId, criar, deletar, listar);

        Cliente cliente = criarClienteMock();
        when(listar.executar()).thenReturn(List.of(cliente));

        ResponseEntity<List<ClienteResponse>> response = controller.listar();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void deveBuscarClientePorId() {
        AtualizarClienteUseCase atualizar = mock(AtualizarClienteUseCase.class);
        BuscarClientePorDocumentoUseCase buscarDoc = mock(BuscarClientePorDocumentoUseCase.class);
        BuscarClientePorIdUseCase buscarId = mock(BuscarClientePorIdUseCase.class);
        CriarClienteUseCase criar = mock(CriarClienteUseCase.class);
        DeletarClienteUseCase deletar = mock(DeletarClienteUseCase.class);
        ListarClientesUseCase listar = mock(ListarClientesUseCase.class);
        ClienteController controller = new ClienteController(atualizar, buscarDoc, buscarId, criar, deletar, listar);

        Cliente cliente = criarClienteMock();
        when(buscarId.executar(1L)).thenReturn(cliente);

        ResponseEntity<ClienteResponse> response = controller.buscarPorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().id());
    }

    @Test
    void deveAtualizarCliente() {
        AtualizarClienteUseCase atualizar = mock(AtualizarClienteUseCase.class);
        BuscarClientePorDocumentoUseCase buscarDoc = mock(BuscarClientePorDocumentoUseCase.class);
        BuscarClientePorIdUseCase buscarId = mock(BuscarClientePorIdUseCase.class);
        CriarClienteUseCase criar = mock(CriarClienteUseCase.class);
        DeletarClienteUseCase deletar = mock(DeletarClienteUseCase.class);
        ListarClientesUseCase listar = mock(ListarClientesUseCase.class);
        ClienteController controller = new ClienteController(atualizar, buscarDoc, buscarId, criar, deletar, listar);

        Cliente cliente = criarClienteMock();
        when(atualizar.executar(eq(1L), any())).thenReturn(cliente);

        ClienteRequest clienteReq = new ClienteRequest("Maria Silva", "52998224725", "11999999999", 10L);
        ResponseEntity<ClienteResponse> response = controller.atualizar(1L, clienteReq);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void deveDeletarCliente() {
        AtualizarClienteUseCase atualizar = mock(AtualizarClienteUseCase.class);
        BuscarClientePorDocumentoUseCase buscarDoc = mock(BuscarClientePorDocumentoUseCase.class);
        BuscarClientePorIdUseCase buscarId = mock(BuscarClientePorIdUseCase.class);
        CriarClienteUseCase criar = mock(CriarClienteUseCase.class);
        DeletarClienteUseCase deletar = mock(DeletarClienteUseCase.class);
        ListarClientesUseCase listar = mock(ListarClientesUseCase.class);
        ClienteController controller = new ClienteController(atualizar, buscarDoc, buscarId, criar, deletar, listar);

        ResponseEntity<Void> response = controller.deletar(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(deletar).executar(1L);
    }

    @Test
    void deveBuscarClientePorDocumento() {
        AtualizarClienteUseCase atualizar = mock(AtualizarClienteUseCase.class);
        BuscarClientePorDocumentoUseCase buscarDoc = mock(BuscarClientePorDocumentoUseCase.class);
        BuscarClientePorIdUseCase buscarId = mock(BuscarClientePorIdUseCase.class);
        CriarClienteUseCase criar = mock(CriarClienteUseCase.class);
        DeletarClienteUseCase deletar = mock(DeletarClienteUseCase.class);
        ListarClientesUseCase listar = mock(ListarClientesUseCase.class);
        ClienteController controller = new ClienteController(atualizar, buscarDoc, buscarId, criar, deletar, listar);

        Cliente cliente = criarClienteMock();
        when(buscarDoc.executar("52998224725")).thenReturn(cliente);

        ResponseEntity<ClienteResponse> response = controller.buscarPorDocumento("52998224725");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("52998224725", response.getBody().documento());
    }
}

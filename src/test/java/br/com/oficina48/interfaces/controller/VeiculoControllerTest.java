package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.VeiculoRequest;
import br.com.oficina48.application.dto.VeiculoResponse;
import br.com.oficina48.application.usecase.veiculo.*;
import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Veiculo;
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

class VeiculoControllerTest {

    private Veiculo criarVeiculoMock() {
        Veiculo veiculo = new Veiculo("Ford", "Ka", 2020, "ABC1234", Cor.PRETO, Combustivel.FLEX, 50000, "12345678901", 10L);
        veiculo.setId(1L);
        return veiculo;
    }

    @Test
    void deveCriarVeiculo() {
        CriarVeiculoUseCase criar = mock(CriarVeiculoUseCase.class);
        ListarVeiculosUseCase listar = mock(ListarVeiculosUseCase.class);
        BuscarVeiculoPorIdUseCase buscarId = mock(BuscarVeiculoPorIdUseCase.class);
        BuscarVeiculoPorClienteUseCase buscarCliente = mock(BuscarVeiculoPorClienteUseCase.class);
        AtualizarVeiculoUseCase atualizar = mock(AtualizarVeiculoUseCase.class);
        DeletarVeiculoUseCase deletar = mock(DeletarVeiculoUseCase.class);
        VeiculoController controller = new VeiculoController(criar, listar, buscarId, buscarCliente, atualizar, deletar);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/veiculos");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        Veiculo veiculo = criarVeiculoMock();
        when(criar.executar(any())).thenReturn(veiculo);

        VeiculoRequest veiculoReq = new VeiculoRequest("Ford", "Ka", 2020, "ABC1234", Cor.PRETO, Combustivel.FLEX, 50000, "12345678901", 10L);
        ResponseEntity<VeiculoResponse> response = controller.criar(veiculoReq);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ABC1234", response.getBody().placa());
    }

    @Test
    void deveListarVeiculos() {
        CriarVeiculoUseCase criar = mock(CriarVeiculoUseCase.class);
        ListarVeiculosUseCase listar = mock(ListarVeiculosUseCase.class);
        BuscarVeiculoPorIdUseCase buscarId = mock(BuscarVeiculoPorIdUseCase.class);
        BuscarVeiculoPorClienteUseCase buscarCliente = mock(BuscarVeiculoPorClienteUseCase.class);
        AtualizarVeiculoUseCase atualizar = mock(AtualizarVeiculoUseCase.class);
        DeletarVeiculoUseCase deletar = mock(DeletarVeiculoUseCase.class);
        VeiculoController controller = new VeiculoController(criar, listar, buscarId, buscarCliente, atualizar, deletar);

        Veiculo veiculo = criarVeiculoMock();
        when(listar.executar()).thenReturn(List.of(veiculo));

        ResponseEntity<List<VeiculoResponse>> response = controller.listar();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void deveBuscarVeiculoPorId() {
        CriarVeiculoUseCase criar = mock(CriarVeiculoUseCase.class);
        ListarVeiculosUseCase listar = mock(ListarVeiculosUseCase.class);
        BuscarVeiculoPorIdUseCase buscarId = mock(BuscarVeiculoPorIdUseCase.class);
        BuscarVeiculoPorClienteUseCase buscarCliente = mock(BuscarVeiculoPorClienteUseCase.class);
        AtualizarVeiculoUseCase atualizar = mock(AtualizarVeiculoUseCase.class);
        DeletarVeiculoUseCase deletar = mock(DeletarVeiculoUseCase.class);
        VeiculoController controller = new VeiculoController(criar, listar, buscarId, buscarCliente, atualizar, deletar);

        Veiculo veiculo = criarVeiculoMock();
        when(buscarId.executar(1L)).thenReturn(veiculo);

        ResponseEntity<VeiculoResponse> response = controller.buscarPorId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().id());
    }

    @Test
    void deveBuscarVeiculoPorCliente() {
        CriarVeiculoUseCase criar = mock(CriarVeiculoUseCase.class);
        ListarVeiculosUseCase listar = mock(ListarVeiculosUseCase.class);
        BuscarVeiculoPorIdUseCase buscarId = mock(BuscarVeiculoPorIdUseCase.class);
        BuscarVeiculoPorClienteUseCase buscarCliente = mock(BuscarVeiculoPorClienteUseCase.class);
        AtualizarVeiculoUseCase atualizar = mock(AtualizarVeiculoUseCase.class);
        DeletarVeiculoUseCase deletar = mock(DeletarVeiculoUseCase.class);
        VeiculoController controller = new VeiculoController(criar, listar, buscarId, buscarCliente, atualizar, deletar);

        Veiculo veiculo = criarVeiculoMock();
        when(buscarCliente.executar(10L)).thenReturn(List.of(veiculo));

        ResponseEntity<List<VeiculoResponse>> response = controller.buscarPorCliente(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void deveAtualizarVeiculo() {
        CriarVeiculoUseCase criar = mock(CriarVeiculoUseCase.class);
        ListarVeiculosUseCase listar = mock(ListarVeiculosUseCase.class);
        BuscarVeiculoPorIdUseCase buscarId = mock(BuscarVeiculoPorIdUseCase.class);
        BuscarVeiculoPorClienteUseCase buscarCliente = mock(BuscarVeiculoPorClienteUseCase.class);
        AtualizarVeiculoUseCase atualizar = mock(AtualizarVeiculoUseCase.class);
        DeletarVeiculoUseCase deletar = mock(DeletarVeiculoUseCase.class);
        VeiculoController controller = new VeiculoController(criar, listar, buscarId, buscarCliente, atualizar, deletar);

        Veiculo veiculo = criarVeiculoMock();
        when(atualizar.executar(eq(1L), any())).thenReturn(veiculo);

        VeiculoRequest veiculoReq = new VeiculoRequest("Ford", "Ka", 2020, "ABC1234", Cor.PRETO, Combustivel.FLEX, 50000, "12345678901", 10L);
        ResponseEntity<VeiculoResponse> response = controller.atualizar(1L, veiculoReq);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void deveDeletarVeiculo() {
        CriarVeiculoUseCase criar = mock(CriarVeiculoUseCase.class);
        ListarVeiculosUseCase listar = mock(ListarVeiculosUseCase.class);
        BuscarVeiculoPorIdUseCase buscarId = mock(BuscarVeiculoPorIdUseCase.class);
        BuscarVeiculoPorClienteUseCase buscarCliente = mock(BuscarVeiculoPorClienteUseCase.class);
        AtualizarVeiculoUseCase atualizar = mock(AtualizarVeiculoUseCase.class);
        DeletarVeiculoUseCase deletar = mock(DeletarVeiculoUseCase.class);
        VeiculoController controller = new VeiculoController(criar, listar, buscarId, buscarCliente, atualizar, deletar);

        ResponseEntity<Void> response = controller.deletar(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(deletar).executar(1L);
    }
}

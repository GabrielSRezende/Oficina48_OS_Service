package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.EditarOrdemServicoRequest;
import br.com.oficina48.application.dto.OrdemServicoRequest;
import br.com.oficina48.application.mapper.OrdemServicoMapper;
import br.com.oficina48.application.usecase.ordemservico.AguardarAprovacaoOrdemServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.BuscarOrdemServicoClienteUseCase;
import br.com.oficina48.application.usecase.ordemservico.BuscarOrdemServicoPorIdUseCase;
import br.com.oficina48.application.usecase.ordemservico.BuscarTodasOSClienteOrdemServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.ConsultarStatusOrdemServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.CriarOrdemServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.DeletarOrdemServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.EditarOrdemServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.FinalizarOrdemServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.IniciarDiagnosticoOrdemServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.ListarOrdensServicoAtivasOrdenadasUseCase;
import br.com.oficina48.application.usecase.ordemservico.ListarOrdensServicoUseCase;
import br.com.oficina48.application.usecase.ordemservico.RecusarOrcamentoOrdemServicoUseCase;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.infrastructure.util.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrdemServicoControllerTest {

    @Test
    void deveCobrirEndpointsDoController() {
        OrdemServicoMapper mapper = mock(OrdemServicoMapper.class);
        CriarOrdemServicoUseCase criar = mock(CriarOrdemServicoUseCase.class);
        ListarOrdensServicoUseCase listar = mock(ListarOrdensServicoUseCase.class);
        BuscarOrdemServicoPorIdUseCase buscarPorId = mock(BuscarOrdemServicoPorIdUseCase.class);
        EditarOrdemServicoUseCase editar = mock(EditarOrdemServicoUseCase.class);
        IniciarDiagnosticoOrdemServicoUseCase iniciar = mock(IniciarDiagnosticoOrdemServicoUseCase.class);
        AguardarAprovacaoOrdemServicoUseCase aguardar = mock(AguardarAprovacaoOrdemServicoUseCase.class);
        FinalizarOrdemServicoUseCase finalizar = mock(FinalizarOrdemServicoUseCase.class);
        BuscarTodasOSClienteOrdemServicoUseCase buscarTodas = mock(BuscarTodasOSClienteOrdemServicoUseCase.class);
        BuscarOrdemServicoClienteUseCase buscarCliente = mock(BuscarOrdemServicoClienteUseCase.class);
        DeletarOrdemServicoUseCase deletar = mock(DeletarOrdemServicoUseCase.class);
        ConsultarStatusOrdemServicoUseCase consultarStatus = mock(ConsultarStatusOrdemServicoUseCase.class);
        RecusarOrcamentoOrdemServicoUseCase recusar = mock(RecusarOrcamentoOrdemServicoUseCase.class);
        ListarOrdensServicoAtivasOrdenadasUseCase listarAtivas = mock(ListarOrdensServicoAtivasOrdenadasUseCase.class);
        OrdemServicoController controller = new OrdemServicoController(
                mapper, criar, listar, buscarPorId, editar, iniciar, aguardar, finalizar,
                buscarTodas, buscarCliente, deletar, consultarStatus, recusar, listarAtivas
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/ordens-servico");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        OrdemServico ordem = ordem();
        when(criar.executar(org.mockito.ArgumentMatchers.any(br.com.oficina48.application.dto.OrdemServicoInput.class))).thenReturn(ordem);
        when(listar.executar()).thenReturn(List.of(ordem));
        when(listarAtivas.executar()).thenReturn(List.of(ordem));
        when(buscarPorId.executar(1L)).thenReturn(ordem);
        when(editar.executar(org.mockito.ArgumentMatchers.eq(1L), org.mockito.ArgumentMatchers.any())).thenReturn(ordem);
        when(consultarStatus.executar(1L)).thenReturn(StatusOrdemServico.RECEBIDA);
        when(mapper.toResponse(ordem)).thenReturn(br.com.oficina48.application.dto.OrdemServicoResponse.fromModel(ordem));

        assertEquals(201, controller.criar(new OrdemServicoRequest(10L, "obs")).getStatusCode().value());
        assertNotNull(controller.criar(new OrdemServicoRequest(10L, "obs")).getHeaders().getLocation());
        assertEquals(1, controller.listar().getBody().size());
        assertEquals(1, controller.listarAtivasOrdenadas().getBody().size());
        assertEquals(1L, controller.buscarPorId(1L).getBody().id());
        assertEquals(200, controller.editarCompleta(1L, new EditarOrdemServicoRequest(10L, "nova")).getStatusCode().value());
        assertEquals(StatusOrdemServico.RECEBIDA, controller.consultarStatus(1L).getBody());

        controller.iniciarDiagnostico(1L);
        controller.aguardarAprovacao(1L);
        controller.finalizar(1L);
        controller.deletar(1L);

        verify(iniciar).executar(1L);
        verify(aguardar).executar(1L);
        verify(finalizar).executar(1L);
        verify(deletar).executar(1L);

        try (MockedStatic<SecurityUtils> security = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getUsuarioId).thenReturn("user@a.com");
            when(buscarTodas.executar("user@a.com")).thenReturn(List.of(ordem));
            when(buscarCliente.executar(1L, "user@a.com")).thenReturn(ordem);

            assertEquals(1, controller.buscarTodasOSCliente().getBody().size());
            assertEquals(1L, controller.buscarOSCliente(1L).getBody().id());
        }

        RequestContextHolder.resetRequestAttributes();
    }

    private OrdemServico ordem() {
        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setStatus(StatusOrdemServico.RECEBIDA);
        ordem.setObservacoes("obs");
        Veiculo veiculo = new Veiculo();
        veiculo.setId(10L);
        ordem.setVeiculo(veiculo);
        ordem.setDataAbertura(java.time.LocalDateTime.now());
        return ordem;
    }
}

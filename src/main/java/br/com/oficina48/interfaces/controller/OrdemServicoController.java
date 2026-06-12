package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.*;
import br.com.oficina48.application.mapper.OrdemServicoMapper;
import br.com.oficina48.application.usecase.ordemservico.*;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.infrastructure.util.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/ordens-servico")
public class OrdemServicoController {

    private final OrdemServicoMapper mapper;
    private final CriarOrdemServicoUseCase criarOrdemServicoUseCase;
    private final ListarOrdensServicoUseCase listarOrdensServicoUseCase;
    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final AdicionarItensOrdemServicoUseCase adicionarItensOrdemServicoUseCase;
    private final EditarOrdemServicoUseCase editarOrdemServicoUseCase;
    private final IniciarDiagnosticoOrdemServicoUseCase iniciarDiagnosticoOrdemServicoUseCase;
    private final AguardarAprovacaoOrdemServicoUseCase aguardarAprovacaoOrdemServicoUseCase;
    private final IniciarExecucaoOrdemServicoUseCase iniciarExecucaoOrdemServicoUseCase;
    private final FinalizarOrdemServicoUseCase finalizarOrdemServicoUseCase;
    private final EntregarOrdemServicoUseCase entregarOrdemServicoUseCase;
    private final AvancarStatusOrdemServicoUseCase avancarStatusOrdemServicoUseCase;
    private final BuscarTodasOSClienteOrdemServicoUseCase buscarTodasOSClienteOrdemServicoUseCase;
    private final BuscarOrdemServicoClienteUseCase buscarOrdemServicoClienteUseCase;
    private final GerarOrcamentoArquivoOrdemServicoUseCase gerarOrcamentoArquivoOrdemServicoUseCase;
    private final DeletarOrdemServicoUseCase deletarOrdemServicoUseCase;
    private final ListarTempoMedioServicosOrdemServicoUseCase listarTempoMedioServicosOrdemServicoUseCase;
    private final ConsultarStatusOrdemServicoUseCase consultarStatusOrdemServicoUseCase;
    private final AprovarOrcamentoOdemServicoUseCase aprovarOrcamentoOdemServicoUseCase;
    private final RecusarOrcamentoOrdemServicoUseCase recusarOrcamentoOrdemServicoUseCase;
    private final ListarOrdensServicoAtivasOrdenadasUseCase listarOrdensServicoAtivasOrdenadasUseCase;

    public OrdemServicoController(OrdemServicoMapper mapper, CriarOrdemServicoUseCase criarOrdemServicoUseCase,
            ListarOrdensServicoUseCase listarOrdensServicoUseCase,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            AdicionarItensOrdemServicoUseCase adicionarItensOrdemServicoUseCase,
            EditarOrdemServicoUseCase editarOrdemServicoUseCase,
            IniciarDiagnosticoOrdemServicoUseCase iniciarDiagnosticoOrdemServicoUseCase,
            AguardarAprovacaoOrdemServicoUseCase aguardarAprovacaoOrdemServicoUseCase,
            IniciarExecucaoOrdemServicoUseCase iniciarExecucaoOrdemServicoUseCase,
            FinalizarOrdemServicoUseCase finalizarOrdemServicoUseCase,
            EntregarOrdemServicoUseCase entregarOrdemServicoUseCase,
            AvancarStatusOrdemServicoUseCase avancarStatusOrdemServicoUseCase,
            BuscarTodasOSClienteOrdemServicoUseCase buscarTodasOSClienteOrdemServicoUseCase,
            BuscarOrdemServicoClienteUseCase buscarOrdemServicoClienteUseCase,
            GerarOrcamentoArquivoOrdemServicoUseCase gerarOrcamentoArquivoOrdemServicoUseCase,
            DeletarOrdemServicoUseCase deletarOrdemServicoUseCase,
            ListarTempoMedioServicosOrdemServicoUseCase listarTempoMedioServicosOrdemServicoUseCase,
            ConsultarStatusOrdemServicoUseCase consultarStatusOrdemServicoUseCase,
            AprovarOrcamentoOdemServicoUseCase aprovarOrcamentoOdemServicoUseCase,
            RecusarOrcamentoOrdemServicoUseCase recusarOrcamentoOrdemServicoUseCase,
            ListarOrdensServicoAtivasOrdenadasUseCase listarOrdensServicoAtivasOrdenadasUseCase) {
        this.mapper = mapper;
        this.criarOrdemServicoUseCase = criarOrdemServicoUseCase;
        this.listarOrdensServicoUseCase = listarOrdensServicoUseCase;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.adicionarItensOrdemServicoUseCase = adicionarItensOrdemServicoUseCase;
        this.editarOrdemServicoUseCase = editarOrdemServicoUseCase;
        this.iniciarDiagnosticoOrdemServicoUseCase = iniciarDiagnosticoOrdemServicoUseCase;
        this.aguardarAprovacaoOrdemServicoUseCase = aguardarAprovacaoOrdemServicoUseCase;
        this.iniciarExecucaoOrdemServicoUseCase = iniciarExecucaoOrdemServicoUseCase;
        this.finalizarOrdemServicoUseCase = finalizarOrdemServicoUseCase;
        this.entregarOrdemServicoUseCase = entregarOrdemServicoUseCase;
        this.avancarStatusOrdemServicoUseCase = avancarStatusOrdemServicoUseCase;
        this.buscarTodasOSClienteOrdemServicoUseCase = buscarTodasOSClienteOrdemServicoUseCase;
        this.buscarOrdemServicoClienteUseCase = buscarOrdemServicoClienteUseCase;
        this.gerarOrcamentoArquivoOrdemServicoUseCase = gerarOrcamentoArquivoOrdemServicoUseCase;
        this.deletarOrdemServicoUseCase = deletarOrdemServicoUseCase;
        this.listarTempoMedioServicosOrdemServicoUseCase = listarTempoMedioServicosOrdemServicoUseCase;
        this.consultarStatusOrdemServicoUseCase = consultarStatusOrdemServicoUseCase;
        this.aprovarOrcamentoOdemServicoUseCase = aprovarOrcamentoOdemServicoUseCase;
        this.recusarOrcamentoOrdemServicoUseCase = recusarOrcamentoOrdemServicoUseCase;
        this.listarOrdensServicoAtivasOrdenadasUseCase = listarOrdensServicoAtivasOrdenadasUseCase;
    }

    @PostMapping
    public ResponseEntity<OrdemServicoResponse> criar(@RequestBody OrdemServicoRequest request) {

        final OrdemServicoInput input = request.toInput();
        final OrdemServico os = criarOrdemServicoUseCase.executar(input);
        final OrdemServicoResponse osResponse = OrdemServicoResponse.fromModel(os);
        final var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(osResponse.id())
                .toUri();
        return ResponseEntity
                .created(location)
                .body(osResponse);
    }

    @GetMapping
    public ResponseEntity<List<OrdemServicoResponse>> listar() {
        final List<OrdemServico> listaOrdemServico = listarOrdensServicoUseCase.executar();
        return ResponseEntity.ok(listaOrdemServico.stream().map(OrdemServicoResponse::fromModel).toList());
    }

    @GetMapping("/ativas-ordenadas")
    public ResponseEntity<List<OrdemServicoResponse>> listarAtivasOrdenadas() {
        final List<OrdemServico> listaOrdemServico = listarOrdensServicoAtivasOrdenadasUseCase.executar();
        return ResponseEntity.ok(listaOrdemServico.stream().map(OrdemServicoResponse::fromModel).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdemServicoResponse> buscarPorId(@PathVariable("id") Long id) {
        final OrdemServico osEncontrada = buscarOrdemServicoPorIdUseCase.executar(id);
        final OrdemServicoResponse ordemServicoResponse = OrdemServicoResponse.fromModel(osEncontrada);
        return ResponseEntity.ok(ordemServicoResponse);
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<Void> adicionarItens(
            @PathVariable("id") Long id,
            @RequestBody AdicionarItensRequest request) {
        final AdicionarItensInput input = request.toInput();
        adicionarItensOrdemServicoUseCase.executar(id, input);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrdemServicoResponse> editarCompleta(
            @PathVariable("id") Long id,
            @RequestBody EditarOrdemServicoRequest request) {
        final EditarOrdemServicoInput input = request.toInput();
        OrdemServico ordemServico = editarOrdemServicoUseCase.executar(id, input);
        OrdemServicoResponse ordemServicoResponse = OrdemServicoResponse.fromModel(ordemServico);
        return ResponseEntity.ok(ordemServicoResponse);
    }

    @PostMapping("/{id}/iniciar-diagnostico")
    public ResponseEntity<Void> iniciarDiagnostico(@PathVariable("id") Long id) {
        iniciarDiagnosticoOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/aguardar-aprovacao")
    public ResponseEntity<Void> aguardarAprovacao(@PathVariable("id") Long id) {
        aguardarAprovacaoOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/aprovar")
    public ResponseEntity<Void> aprovar(@PathVariable("id") Long id) {
        aprovarOrcamentoOdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/iniciar-execucao")
    public ResponseEntity<Void> iniciarExecucao(@PathVariable("id") Long id) {
        iniciarExecucaoOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/finalizar")
    public ResponseEntity<Void> finalizar(@PathVariable("id") Long id) {
        finalizarOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/entregar")
    public ResponseEntity<Void> entregar(@PathVariable("id") Long id) {
        entregarOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/avancar-status")
    public ResponseEntity<Void> avancarStatus(@PathVariable("id") Long id) {
        avancarStatusOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cliente")
    public ResponseEntity<List<OrdemServicoResponse>> buscarTodasOSCliente() {
        String usuarioLogin = SecurityUtils.getUsuarioId();

        var ordens = buscarTodasOSClienteOrdemServicoUseCase.executar(usuarioLogin)
                .stream()
                .map(mapper::toResponse)
                .toList();

        return ResponseEntity.ok(ordens);
    }

    @GetMapping("/{id}/cliente")
    public ResponseEntity<OrdemServicoResponse> buscarOSCliente(
            @PathVariable("id") Long id) {
        String usuarioLogin = SecurityUtils.getUsuarioId();

        OrdemServico ordem = buscarOrdemServicoClienteUseCase.executar(id, usuarioLogin);

        return ResponseEntity.ok(mapper.toResponse(ordem));
    }

    @PostMapping("/{id}/orcamento/arquivo")
    public ResponseEntity<Void> gerarOrcamentoArquivo(
            @PathVariable("id") Long id) {
        gerarOrcamentoArquivoOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/servicos/tempo-medio")
    public ResponseEntity<List<ServicoTempoMedioResponse>> tempoMedioServicos() {
        List<ServicoTempoMedioResponse> listServicoTempoMedioResponse = listarTempoMedioServicosOrdemServicoUseCase
                .executar();
        return ResponseEntity.ok(listServicoTempoMedioResponse);
    }

    @GetMapping("/{id}/consultar-status")
    public ResponseEntity<StatusOrdemServico> consultarStatus(@PathVariable("id") Long id) {
        StatusOrdemServico status = consultarStatusOrdemServicoUseCase.executar(id);
        return ResponseEntity.ok(status);
    }

    @PostMapping("/{id}/aprovar-orcamento")
    public ResponseEntity<Void> aprovarOrcamento(@PathVariable Long id) {
        aprovarOrcamentoOdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/recusar-orcamento")
    public ResponseEntity<Void> recusarOrcamento(@PathVariable Long id) {
        recusarOrcamentoOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        deletarOrdemServicoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

}

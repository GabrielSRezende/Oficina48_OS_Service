package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.VeiculoRequest;
import br.com.oficina48.application.dto.VeiculoResponse;
import br.com.oficina48.application.usecase.veiculo.*;
import br.com.oficina48.domain.model.Veiculo;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/veiculos")
public class VeiculoController {

    private final CriarVeiculoUseCase criarVeiculoUseCase;
    private final ListarVeiculosUseCase listarVeiculosUseCase;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;
    private final BuscarVeiculoPorClienteUseCase buscarVeiculoPorClienteUseCase;
    private final AtualizarVeiculoUseCase atualizarVeiculoUseCase;
    private final DeletarVeiculoUseCase deletarVeiculoUseCase;

    public VeiculoController(CriarVeiculoUseCase criarVeiculoUseCase, ListarVeiculosUseCase listarVeiculosUseCase, BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase, BuscarVeiculoPorClienteUseCase buscarVeiculoPorClienteUseCase, AtualizarVeiculoUseCase atualizarVeiculoUseCase, DeletarVeiculoUseCase deletarVeiculoUseCase) {
        this.criarVeiculoUseCase = criarVeiculoUseCase;
        this.listarVeiculosUseCase = listarVeiculosUseCase;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
        this.buscarVeiculoPorClienteUseCase = buscarVeiculoPorClienteUseCase;
        this.atualizarVeiculoUseCase = atualizarVeiculoUseCase;
        this.deletarVeiculoUseCase = deletarVeiculoUseCase;
    }

    @PostMapping
    public ResponseEntity<VeiculoResponse> criar(@RequestBody @Valid VeiculoRequest req) {
        final Veiculo veiculo = req.createModel();
        final Veiculo veiculoSalvo = criarVeiculoUseCase.executar(veiculo);
        final VeiculoResponse veiculoResponse = VeiculoResponse.fromModel(veiculoSalvo);
        final var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(veiculoResponse.id())
                .toUri();
        return ResponseEntity
                .created(location)
                .body(veiculoResponse);
    }

    @GetMapping
    public ResponseEntity<List<VeiculoResponse>> listar() {
        final List<Veiculo> listaVeiculos = listarVeiculosUseCase.executar();
        return ResponseEntity.ok(listaVeiculos.stream().map(VeiculoResponse::fromModel).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VeiculoResponse> buscarPorId(@PathVariable("id") Long id) {
        final Veiculo veiculoEncontrado = buscarVeiculoPorIdUseCase.executar(id);
        final VeiculoResponse veiculoResponse = VeiculoResponse.fromModel(veiculoEncontrado);
        return ResponseEntity.ok(veiculoResponse);
    }

    @GetMapping("/cliente/{id}")
    public ResponseEntity<List<VeiculoResponse>> buscarPorCliente(@PathVariable("id") Long clienteId) {
        final List<Veiculo> listaVeiculos = buscarVeiculoPorClienteUseCase.executar(clienteId);
        return ResponseEntity.ok(listaVeiculos.stream().map(VeiculoResponse::fromModel).toList());
    }

    @PutMapping("/{id}")
    public ResponseEntity<VeiculoResponse> atualizar(@PathVariable("id") Long id, @RequestBody @Valid VeiculoRequest req) {
        final Veiculo veiculo = req.createModel();
        final Veiculo veiculoAtualizado = atualizarVeiculoUseCase.executar(id, veiculo);
        final VeiculoResponse veiculoResponse = VeiculoResponse.fromModel(veiculoAtualizado);
        return ResponseEntity.ok(veiculoResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        deletarVeiculoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

}

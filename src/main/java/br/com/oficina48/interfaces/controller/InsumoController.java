package br.com.oficina48.interfaces.controller;

import java.util.List;

import br.com.oficina48.application.usecase.insumo.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.com.oficina48.application.dto.InsumoRequest;
import br.com.oficina48.application.dto.InsumoResponse;
import br.com.oficina48.domain.model.Insumo;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/insumos")
public class InsumoController {

    private final AtualizarInsumoUseCase atualizarInsumoUseCase;
    private final BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;
    private final CriarInsumoUseCase criarInsumoUseCase;
    private final DeletarInsumoUseCase deletarInsumoUseCase;
    private final ListarInsumosUseCase listarInsumosUseCase;

    public InsumoController(AtualizarInsumoUseCase atualizarInsumoUseCase, BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase, CriarInsumoUseCase criarInsumoUseCase, DeletarInsumoUseCase deletarInsumoUseCase, ListarInsumosUseCase listarInsumosUseCase) {
        this.atualizarInsumoUseCase = atualizarInsumoUseCase;
        this.buscarInsumoPorIdUseCase = buscarInsumoPorIdUseCase;
        this.criarInsumoUseCase = criarInsumoUseCase;
        this.deletarInsumoUseCase = deletarInsumoUseCase;
        this.listarInsumosUseCase = listarInsumosUseCase;
    }

    @PostMapping
    public ResponseEntity<InsumoResponse> criar(@RequestBody @Valid InsumoRequest request) {
        final Insumo insumo = request.createModel();
        final Insumo insumoSalvo = criarInsumoUseCase.executar(insumo);
        final InsumoResponse insumoResponse = InsumoResponse.fromModel(insumoSalvo);
        final var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(insumoResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(insumoResponse);
    }

    @GetMapping
    public ResponseEntity<List<InsumoResponse>> listar() {
        List<Insumo> listaInsumos = listarInsumosUseCase.executar();
        return ResponseEntity.ok().body(listaInsumos.stream().map(InsumoResponse::fromModel).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InsumoResponse> buscarPorId(@PathVariable("id") Long id) {
        Insumo insumoEncontrado = buscarInsumoPorIdUseCase.executar(id);
        InsumoResponse insumoResponse = InsumoResponse.fromModel(insumoEncontrado);
        return ResponseEntity.ok(insumoResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InsumoResponse> atualizar(@PathVariable("id") Long id, @RequestBody InsumoRequest request) {
        Insumo insumo = request.createModel();
        Insumo insumoAtualizado = atualizarInsumoUseCase.executar(id, insumo);
        InsumoResponse insumoResponse = InsumoResponse.fromModel(insumoAtualizado);
        return ResponseEntity.ok(insumoResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        deletarInsumoUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }



}

package br.com.oficina48.interfaces.controller;

import java.util.List;

import br.com.oficina48.application.usecase.peca.*;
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
import br.com.oficina48.application.dto.PecaRequest;
import br.com.oficina48.application.dto.PecaResponse;
import br.com.oficina48.domain.model.Peca;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/pecas")
public class PecaController {

    private final AtualizarPecaUseCase atualizarPecaUseCase;
    private final BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;
    private final CriarPecaUseCase criarPecaUseCase;
    private final DeletarPecaUseCase deletarPecaUseCase;
    private final ListarPecasUseCase listarPecasUseCase;

    public PecaController(AtualizarPecaUseCase atualizarPecaUseCase, BuscarPecaPorIdUseCase buscarPecaPorIdUseCase, CriarPecaUseCase criarPecaUseCase, DeletarPecaUseCase deletarPecaUseCase, ListarPecasUseCase listarPecasUseCase) {
        this.atualizarPecaUseCase = atualizarPecaUseCase;
        this.buscarPecaPorIdUseCase = buscarPecaPorIdUseCase;
        this.criarPecaUseCase = criarPecaUseCase;
        this.deletarPecaUseCase = deletarPecaUseCase;
        this.listarPecasUseCase = listarPecasUseCase;
    }

    @PostMapping
    public ResponseEntity<PecaResponse> criar(@RequestBody @Valid PecaRequest request) {
        final Peca peca = request.createModel();
        final Peca pecaSalva = criarPecaUseCase.executar(peca);
        final PecaResponse pecaResponse = PecaResponse.fromModel(pecaSalva);
        final var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(pecaResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(pecaResponse);
    }

    @GetMapping
    public ResponseEntity<List<PecaResponse>> listar() {
        List<Peca> listaPecas = listarPecasUseCase.executar();
        return ResponseEntity.ok(listaPecas.stream().map(PecaResponse::fromModel).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PecaResponse> buscarPorId(@PathVariable("id") Long id) {
        Peca pecaEncontrada = buscarPecaPorIdUseCase.executar(id);
        PecaResponse pecaResponse = PecaResponse.fromModel(pecaEncontrada);
        return ResponseEntity.ok(pecaResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PecaResponse> atualizar(@PathVariable("id") Long id, @RequestBody @Valid PecaRequest request) {
        Peca peca = request.createModel();
        Peca pecaAtualizada = atualizarPecaUseCase.executar(id, peca);
        PecaResponse pecaResponse = PecaResponse.fromModel(pecaAtualizada);
        return ResponseEntity.ok(pecaResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        deletarPecaUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }
}

package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.ServicoRequest;
import br.com.oficina48.application.dto.ServicoResponse;
import br.com.oficina48.application.usecase.servico.AtualizarServicoUseCase;
import br.com.oficina48.application.usecase.servico.CriarServicoUseCase;
import br.com.oficina48.application.usecase.servico.ExcluirServicoUseCase;
import br.com.oficina48.application.usecase.servico.ListarServicoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/servicos")
public class ServicoController {

    private final CriarServicoUseCase criarServicoUseCase;
    private final ListarServicoUseCase listarServicoUseCase;
    private final AtualizarServicoUseCase atualizarServicoUseCase;
    private final ExcluirServicoUseCase excluirServicoUseCase;

    public ServicoController(CriarServicoUseCase criarServicoUseCase, ListarServicoUseCase listarServicoUseCase, AtualizarServicoUseCase atualizarServicoUseCase, ExcluirServicoUseCase excluirServicoUseCase) {
        this.criarServicoUseCase = criarServicoUseCase;
        this.listarServicoUseCase = listarServicoUseCase;
        this.atualizarServicoUseCase = atualizarServicoUseCase;
        this.excluirServicoUseCase = excluirServicoUseCase;
    }

    @PostMapping("/criar")
    public ResponseEntity<ServicoResponse> criarServico(@RequestBody @Valid ServicoRequest servicoRequest) {
        final var servico = servicoRequest.createModel();
        final var servicoSalvo = this.criarServicoUseCase.executar(servico);
        final var servicoResponse = ServicoResponse.fromModel(servicoSalvo);
        final var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(servicoResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(servicoResponse);
    }

    @GetMapping
    public ResponseEntity<List<ServicoResponse>> listarServicos() {
        final var listaServicos = this.listarServicoUseCase.executar();
        return ResponseEntity.ok().body(listaServicos.stream().map(ServicoResponse::fromModel).toList());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicoResponse> atualizar(@PathVariable("id") Long id, @RequestBody @Valid ServicoRequest servicoRequest) {
        final var servico = servicoRequest.createModel();
        final var servicoAtualizado = this.atualizarServicoUseCase.executar(id, servico);
        final var servicoResponse = ServicoResponse.fromModel(servicoAtualizado);
        return ResponseEntity.ok(servicoResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        this.excluirServicoUseCase.executar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}

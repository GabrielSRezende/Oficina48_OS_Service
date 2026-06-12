package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.ClienteRequest;
import br.com.oficina48.application.dto.ClienteResponse;
import br.com.oficina48.application.usecase.cliente.*;
import br.com.oficina48.domain.model.Cliente;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final AtualizarClienteUseCase atualizarClienteUseCase;
    private final BuscarClientePorDocumentoUseCase buscarClientePorDocumentoUseCase;
    private final BuscarClientePorIdUseCase buscarClientePorIdUseCase;
    private final CriarClienteUseCase criarClienteUseCase;
    private final DeletarClienteUseCase deletarClienteUseCase;
    private final ListarClientesUseCase listarClientesUseCase;

    public ClienteController(AtualizarClienteUseCase atualizarClienteUseCase, BuscarClientePorDocumentoUseCase buscarClientePorDocumentoUseCase, BuscarClientePorIdUseCase buscarClientePorIdUseCase, CriarClienteUseCase criarClienteUseCase, DeletarClienteUseCase deletarClienteUseCase, ListarClientesUseCase listarClientesUseCase) {
        this.atualizarClienteUseCase = atualizarClienteUseCase;
        this.buscarClientePorDocumentoUseCase = buscarClientePorDocumentoUseCase;
        this.buscarClientePorIdUseCase = buscarClientePorIdUseCase;
        this.criarClienteUseCase = criarClienteUseCase;
        this.deletarClienteUseCase = deletarClienteUseCase;
        this.listarClientesUseCase = listarClientesUseCase;
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> criar(@RequestBody ClienteRequest req) {
        final Cliente cliente = req.createModel();
        final Cliente clienteSalvo = this.criarClienteUseCase.executar(cliente);
        final ClienteResponse clienteResponse = ClienteResponse.fromModel(clienteSalvo);
        final var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(clienteResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(clienteResponse);
    }


    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listar() {
        final var listaClientes = this.listarClientesUseCase.executar();
        return ResponseEntity.ok().body(listaClientes.stream().map(ClienteResponse::fromModel).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable Long id) {
        final Cliente clienteEncontrado = this.buscarClientePorIdUseCase.executar(id);
        final ClienteResponse clienteResponse = ClienteResponse.fromModel(clienteEncontrado);
        return ResponseEntity.ok(clienteResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> atualizar(
            @PathVariable("id") Long id,
            @RequestBody @Valid ClienteRequest req
    ) {
        final Cliente cliente = req.createModel();
        final Cliente clienteAtualizado = this.atualizarClienteUseCase.executar(id, cliente);

        final ClienteResponse clienteResponse = ClienteResponse.fromModel(clienteAtualizado);
        return ResponseEntity.ok(clienteResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable("id")  Long id) {
        this.deletarClienteUseCase.executar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/documento/{documento}")
    public ResponseEntity<ClienteResponse> buscarPorDocumento(@PathVariable("documento") String documento) {
        Cliente cliente = buscarClientePorDocumentoUseCase.executar(documento);
        ClienteResponse clienteResponse = ClienteResponse.fromModel(cliente);
        return ResponseEntity.ok(clienteResponse);
    }
}

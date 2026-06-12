package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.UsuarioRequest;
import br.com.oficina48.application.dto.UsuarioResponse;
import br.com.oficina48.application.usecase.usuario.AtualizarUsuarioUseCase;
import br.com.oficina48.application.usecase.usuario.CriarUsuarioUseCase;
import br.com.oficina48.application.usecase.usuario.DeletarUsuarioUseCase;
import br.com.oficina48.application.usecase.usuario.ListarUsuariosUseCase;
import br.com.oficina48.domain.model.Usuario;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final CriarUsuarioUseCase criarUsuarioUseCase;
    private final ListarUsuariosUseCase listarUsuariosUseCase;
    private final AtualizarUsuarioUseCase atualizarUsuarioUseCase;
    private final DeletarUsuarioUseCase deletarUsuarioUseCase;

    public UsuarioController(CriarUsuarioUseCase criarUsuarioUseCase, ListarUsuariosUseCase listarUsuariosUseCase, AtualizarUsuarioUseCase atualizarUsuarioUseCase, DeletarUsuarioUseCase deletarUsuarioUseCase) {
        this.criarUsuarioUseCase = criarUsuarioUseCase;
        this.listarUsuariosUseCase = listarUsuariosUseCase;
        this.atualizarUsuarioUseCase = atualizarUsuarioUseCase;
        this.deletarUsuarioUseCase = deletarUsuarioUseCase;
    }

    @PostMapping("/criar")
    public ResponseEntity<UsuarioResponse> criar(@RequestBody @Valid UsuarioRequest req) {
        final Usuario usuario = req.createModel();
        final Usuario usuarioSalvo = criarUsuarioUseCase.executar(usuario, req.perfis());
        final UsuarioResponse usuarioResponse = UsuarioResponse.fromModel(usuarioSalvo);
        final var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(usuarioResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(usuarioResponse);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {
        final List<Usuario> listaUsuarios = listarUsuariosUseCase.executar();
        return ResponseEntity.ok(listaUsuarios.stream().map(UsuarioResponse::fromModel).toList());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> atualizar(@PathVariable("id") Long id, @RequestBody @Valid UsuarioRequest req) {
        Usuario usuario = req.createModel();
        Usuario usuarioAtualizado = atualizarUsuarioUseCase.executar(id, usuario, req.perfis());
        UsuarioResponse usuarioResponse = UsuarioResponse.fromModel(usuarioAtualizado);
        return ResponseEntity.ok(usuarioResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable("id") Long id) {
        deletarUsuarioUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

}


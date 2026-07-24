package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.UsuarioRequest;
import br.com.oficina48.application.dto.UsuarioResponse;
import br.com.oficina48.application.usecase.usuario.AtualizarUsuarioUseCase;
import br.com.oficina48.application.usecase.usuario.CriarUsuarioUseCase;
import br.com.oficina48.application.usecase.usuario.DeletarUsuarioUseCase;
import br.com.oficina48.application.usecase.usuario.ListarUsuariosUseCase;
import br.com.oficina48.domain.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioControllerTest {

    @Test
    void deveCriarUsuario() {
        CriarUsuarioUseCase criar = mock(CriarUsuarioUseCase.class);
        ListarUsuariosUseCase listar = mock(ListarUsuariosUseCase.class);
        AtualizarUsuarioUseCase atualizar = mock(AtualizarUsuarioUseCase.class);
        DeletarUsuarioUseCase deletar = mock(DeletarUsuarioUseCase.class);
        UsuarioController controller = new UsuarioController(criar, listar, atualizar, deletar);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/usuarios/criar");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        Usuario usuario = new Usuario("João", "joao@email.com", "senha123");
        usuario.setId(1L);
        when(criar.executar(any(), any())).thenReturn(usuario);

        UsuarioRequest usuarioReq = new UsuarioRequest("João", "joao@email.com", "senha123", Set.of(1L));
        ResponseEntity<UsuarioResponse> response = controller.criar(usuarioReq);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("João", response.getBody().nome());
    }

    @Test
    void deveListarUsuarios() {
        CriarUsuarioUseCase criar = mock(CriarUsuarioUseCase.class);
        ListarUsuariosUseCase listar = mock(ListarUsuariosUseCase.class);
        AtualizarUsuarioUseCase atualizar = mock(AtualizarUsuarioUseCase.class);
        DeletarUsuarioUseCase deletar = mock(DeletarUsuarioUseCase.class);
        UsuarioController controller = new UsuarioController(criar, listar, atualizar, deletar);

        Usuario usuario = new Usuario("João", "joao@email.com", "senha123");
        usuario.setId(1L);
        when(listar.executar()).thenReturn(List.of(usuario));

        ResponseEntity<List<UsuarioResponse>> response = controller.listar();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void deveAtualizarUsuario() {
        CriarUsuarioUseCase criar = mock(CriarUsuarioUseCase.class);
        ListarUsuariosUseCase listar = mock(ListarUsuariosUseCase.class);
        AtualizarUsuarioUseCase atualizar = mock(AtualizarUsuarioUseCase.class);
        DeletarUsuarioUseCase deletar = mock(DeletarUsuarioUseCase.class);
        UsuarioController controller = new UsuarioController(criar, listar, atualizar, deletar);

        Usuario usuario = new Usuario("João Atualizado", "joao@email.com", "senha123");
        usuario.setId(1L);
        when(atualizar.executar(eq(1L), any(), any())).thenReturn(usuario);

        UsuarioRequest usuarioReq = new UsuarioRequest("João Atualizado", "joao@email.com", "senha123", Set.of(1L));
        ResponseEntity<UsuarioResponse> response = controller.atualizar(1L, usuarioReq);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("João Atualizado", response.getBody().nome());
    }

    @Test
    void deveDeletarUsuario() {
        CriarUsuarioUseCase criar = mock(CriarUsuarioUseCase.class);
        ListarUsuariosUseCase listar = mock(ListarUsuariosUseCase.class);
        AtualizarUsuarioUseCase atualizar = mock(AtualizarUsuarioUseCase.class);
        DeletarUsuarioUseCase deletar = mock(DeletarUsuarioUseCase.class);
        UsuarioController controller = new UsuarioController(criar, listar, atualizar, deletar);

        ResponseEntity<Void> response = controller.deletar(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(deletar).executar(1L);
    }
}

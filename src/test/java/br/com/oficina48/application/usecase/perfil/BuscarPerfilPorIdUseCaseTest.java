package br.com.oficina48.application.usecase.perfil;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.repository.PerfilRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscarPerfilPorIdUseCaseTest {

    @Mock
    private PerfilRepository repository;

    @InjectMocks
    private BuscarPerfilPorIdUseCase useCase;

    @Test
    @DisplayName("Deve buscar perfil por id")
    void deveBuscarPerfilPorId() {
        Perfil perfil = TestFixtures.perfil(1L, "ADMIN");

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(perfil));

        Perfil resultado = useCase.executar(1L);

        assertSame(perfil, resultado);
        verify(repository).buscarPorId(1L);
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar perfil inexistente")
    void deveLancarExcecaoAoBuscarPerfilInexistente() {
        when(repository.buscarPorId(99L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar(99L)
        );

        assertEquals("Perfil com id [99] não encontrado.", exception.getMessage());
    }
}

package br.com.oficina48.infrastructure.util;

import br.com.oficina48.infrastructure.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SecurityUtilsTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveLancarExcecaoQuandoNaoAutenticado() {
        SecurityContextHolder.clearContext();
        assertThrows(BusinessException.class, SecurityUtils::getUsuarioId);
    }

    @Test
    void deveRetornarNomeDoUsuarioQuandoAutenticado() {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken("user-123", "pass", java.util.List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertEquals("user-123", SecurityUtils.getUsuarioId());
    }
}

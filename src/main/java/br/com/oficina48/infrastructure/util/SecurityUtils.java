package br.com.oficina48.infrastructure.util;

import br.com.oficina48.infrastructure.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
        // Construtor privado para evitar instanciação
    }

    public static String getUsuarioId() {
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException("Usuário não autenticado");
        }

        return auth.getName();
    }
}

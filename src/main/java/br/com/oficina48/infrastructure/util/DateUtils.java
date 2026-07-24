package br.com.oficina48.infrastructure.util;

import java.time.ZoneId;

public final class DateUtils {

    public static final ZoneId DEFAULT_ZONE_ID = ZoneId.of("America/Sao_Paulo");

    private DateUtils() {
        // Construtor privado para evitar instanciação
    }
}

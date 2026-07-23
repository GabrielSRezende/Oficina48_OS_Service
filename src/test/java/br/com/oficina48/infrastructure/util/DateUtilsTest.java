package br.com.oficina48.infrastructure.util;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DateUtilsTest {

    @Test
    void devePossuirZoneIdPadrao() {
        assertNotNull(DateUtils.DEFAULT_ZONE_ID);
    }

    @Test
    void deveTestarConstrutorPrivado() throws Exception {
        Constructor<DateUtils> constructor = DateUtils.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        try {
            constructor.newInstance();
        } catch (InvocationTargetException e) {
            // Construtor utilitário invocado via reflexão
        }
    }
}

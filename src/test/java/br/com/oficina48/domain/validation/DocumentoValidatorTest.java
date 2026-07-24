package br.com.oficina48.domain.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentoValidatorTest {

    @Test
    void deveRetornarFalsoParaDocumentoNuloOuVazio() {
        assertFalse(DocumentoValidator.isValido(null));
        assertFalse(DocumentoValidator.isValido(""));
        assertFalse(DocumentoValidator.isValido("   "));
    }

    @Test
    void deveRetornarFalsoParaTamanhoInvalido() {
        assertFalse(DocumentoValidator.isValido("12345"));
        assertFalse(DocumentoValidator.isValido("123456789012")); // 12 digitos
    }

    @Test
    void deveValidarCpfValidoEInvalido() {
        // CPF com digitos repetidos
        assertFalse(DocumentoValidator.isValido("11111111111"));
        assertFalse(DocumentoValidator.isValido("00000000000"));

        // CPF com digitos verificadores invalidos
        assertFalse(DocumentoValidator.isValido("12345678900"));

        // CPF valido
        assertTrue(DocumentoValidator.isValido("52998224725"));
    }

    @Test
    void deveValidarCnpjValidoEInvalido() {
        // CNPJ com digitos repetidos
        assertFalse(DocumentoValidator.isValido("11111111111111"));
        assertFalse(DocumentoValidator.isValido("00000000000000"));

        // CNPJ com digitos verificadores invalidos
        assertFalse(DocumentoValidator.isValido("11222333000100"));

        // CNPJ valido (00.000.000/0001-91)
        assertTrue(DocumentoValidator.isValido("00000000000191"));
    }
}

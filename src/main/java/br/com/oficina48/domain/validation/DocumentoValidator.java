package br.com.oficina48.domain.validation;

public class DocumentoValidator {

    public static boolean isValido(String documento) {
        if (documento == null || documento.isBlank()) {
            return false;
        }

        String doc = documento.replaceAll("\\D", "");

        if (doc.length() == 11) {
            return isCpf(doc);
        }

        if (doc.length() == 14) {
            return isCnpj(doc);
        }

        return false;
    }

    private static boolean isCpf(String cpf) {
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        try {
            int digito1 = calcularDigitoCpf(cpf.substring(0, 9), 10);
            int digito2 = calcularDigitoCpf(cpf.substring(0, 9) + digito1, 11);

            return cpf.equals(cpf.substring(0, 9) + digito1 + digito2);
        } catch (Exception e) {
            return false;
        }
    }

    private static int calcularDigitoCpf(String base, int pesoInicial) {
        int soma = 0;
        int peso = pesoInicial;

        for (char c : base.toCharArray()) {
            soma += (c - '0') * peso--;
        }

        int resto = soma % 11;
        return (resto < 2) ? 0 : 11 - resto;
    }

    private static boolean isCnpj(String cnpj) {
        if (cnpj.matches("(\\d)\\1{13}")) {
            return false;
        }

        try {
            int digito1 = calcularDigitoCnpj(cnpj.substring(0, 12), new int[]{5,4,3,2,9,8,7,6,5,4,3,2});
            int digito2 = calcularDigitoCnpj(
                    cnpj.substring(0, 12) + digito1,
                    new int[]{6,5,4,3,2,9,8,7,6,5,4,3,2}
            );

            return cnpj.equals(cnpj.substring(0, 12) + digito1 + digito2);
        } catch (Exception e) {
            return false;
        }
    }

    private static int calcularDigitoCnpj(String base, int[] pesos) {
        int soma = 0;

        for (int i = 0; i < base.length(); i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }

        int resto = soma % 11;
        return (resto < 2) ? 0 : 11 - resto;
    }
}

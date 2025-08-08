
package br.gov.mg.sefaz.guardiaofiscal.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CNPJValidator implements ConstraintValidator<CNPJ, String> {

    @Override
    public void initialize(CNPJ constraintAnnotation) {
        // Inicialização se necessária
    }

    @Override
    public boolean isValid(String cnpj, ConstraintValidatorContext context) {
        if (cnpj == null || cnpj.trim().isEmpty()) {
            return false;
        }

        // Remove caracteres não numéricos
        String cnpjLimpo = cnpj.replaceAll("[^0-9]", "");

        // Verifica se tem 14 dígitos
        if (cnpjLimpo.length() != 14) {
            return false;
        }

        // Verifica se todos os dígitos são iguais
        if (cnpjLimpo.matches("(\\d)\\1{13}")) {
            return false;
        }

        try {
            // Calcula o primeiro dígito verificador
            int soma = 0;
            int peso = 5;
            for (int i = 0; i < 12; i++) {
                soma += Character.getNumericValue(cnpjLimpo.charAt(i)) * peso;
                peso = (peso == 2) ? 9 : peso - 1;
            }
            int primeiroDigito = (soma % 11 < 2) ? 0 : 11 - (soma % 11);

            // Calcula o segundo dígito verificador
            soma = 0;
            peso = 6;
            for (int i = 0; i < 13; i++) {
                soma += Character.getNumericValue(cnpjLimpo.charAt(i)) * peso;
                peso = (peso == 2) ? 9 : peso - 1;
            }
            int segundoDigito = (soma % 11 < 2) ? 0 : 11 - (soma % 11);

            // Verifica se os dígitos calculados conferem com os informados
            return Character.getNumericValue(cnpjLimpo.charAt(12)) == primeiroDigito &&
                   Character.getNumericValue(cnpjLimpo.charAt(13)) == segundoDigito;

        } catch (Exception e) {
            return false;
        }
    }
}

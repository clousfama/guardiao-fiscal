
package br.gov.mg.sefaz.guardiaofiscal.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CNPJ Validator Tests")
class CNPJValidatorTest {

    private CNPJValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CNPJValidator();
    }

    @Test
    @DisplayName("Deve validar CNPJ válido com formatação")
    void deveValidarCnpjValidoComFormatacao() {
        String cnpjValido = "11.222.333/0001-81";
        assertTrue(validator.isValid(cnpjValido, null));
    }

    @Test
    @DisplayName("Deve validar CNPJ válido sem formatação")
    void deveValidarCnpjValidoSemFormatacao() {
        String cnpjValido = "11222333000181";
        assertTrue(validator.isValid(cnpjValido, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "11.222.333/0001-81", // CNPJ válido calculado
        "12.345.678/0001-95"  // CNPJ válido calculado
    })
    @DisplayName("Deve validar CNPJs válidos conhecidos")
    void deveValidarCnpjsValidosConhecidos(String cnpj) {
        assertTrue(validator.isValid(cnpj, null));
    }

    @Test
    @DisplayName("Deve rejeitar CNPJ nulo")
    void deveRejeitarCnpjNulo() {
        assertFalse(validator.isValid(null, null));
    }

    @Test
    @DisplayName("Deve rejeitar CNPJ vazio")
    void deveRejeitarCnpjVazio() {
        assertFalse(validator.isValid("", null));
        assertFalse(validator.isValid("   ", null));
    }

    @Test
    @DisplayName("Deve rejeitar CNPJ com menos de 14 dígitos")
    void deveRejeitarCnpjComMenosDe14Digitos() {
        String cnpjInvalido = "1122233300018";
        assertFalse(validator.isValid(cnpjInvalido, null));
    }

    @Test
    @DisplayName("Deve rejeitar CNPJ com mais de 14 dígitos")
    void deveRejeitarCnpjComMaisDe14Digitos() {
        String cnpjInvalido = "112223330001811";
        assertFalse(validator.isValid(cnpjInvalido, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "11111111111111",
        "22222222222222",
        "00000000000000"
    })
    @DisplayName("Deve rejeitar CNPJ com todos os dígitos iguais")
    void deveRejeitarCnpjComTodosDigitosIguais(String cnpj) {
        assertFalse(validator.isValid(cnpj, null));
    }

    @Test
    @DisplayName("Deve rejeitar CNPJ com dígitos verificadores inválidos")
    void deveRejeitarCnpjComDigitosVerificadoresInvalidos() {
        String cnpjInvalido = "11222333000180"; // Último dígito alterado
        assertFalse(validator.isValid(cnpjInvalido, null));
    }

    @Test
    @DisplayName("Deve rejeitar CNPJ com caracteres não numéricos")
    void deveRejeitarCnpjComCaracteresNaoNumericos() {
        String cnpjInvalido = "1122233300018A";
        assertFalse(validator.isValid(cnpjInvalido, null));
    }
}

package br.gov.mg.sefaz.guardiaofiscal.dto;

import br.gov.mg.sefaz.guardiaofiscal.validation.CNPJ;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

// "Formulário" para receber dados para criar uma nova Nota Fiscal
@Data
public class NotaFiscalRequestDTO {
    // Note que não temos o campo 'id' aqui! O cliente não pode defini-lo.
    
    @NotBlank(message = "CNPJ do emissor é obrigatório")
    @CNPJ(message = "CNPJ do emissor deve ser válido")
    private String cnpjEmissor;
    
    @NotBlank(message = "CNPJ do destinatário é obrigatório")
    @CNPJ(message = "CNPJ do destinatário deve ser válido")
    private String cnpjDestinatario;
    
    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "Valor deve ter no máximo 10 dígitos inteiros e 2 decimais")
    private BigDecimal valor;
    
    @NotNull(message = "Data de emissão é obrigatória")
    @PastOrPresent(message = "Data de emissão não pode ser futura")
    private LocalDate dataEmissao;
}

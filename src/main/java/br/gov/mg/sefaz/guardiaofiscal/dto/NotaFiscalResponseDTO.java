package br.gov.mg.sefaz.guardiaofiscal.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

// "Formulário" que enviaremos como resposta
@Data
public class NotaFiscalResponseDTO {
    // Aqui nós temos o 'id', pois a nota já foi salva e possui um.
    private Long id;
    private String cnpjEmissor;
    private String cnpjDestinatario;
    private BigDecimal valor;
    private LocalDate dataEmissao;
}

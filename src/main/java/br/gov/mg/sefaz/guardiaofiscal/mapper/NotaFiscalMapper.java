package br.gov.mg.sefaz.guardiaofiscal.mapper;

import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalRequestDTO;
import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalResponseDTO;
import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import org.springframework.stereotype.Component;

@Component // Anotação para que o Spring possa injetar esta classe em outras
public class NotaFiscalMapper {

    public NotaFiscal toEntity(NotaFiscalRequestDTO dto) {
        NotaFiscal entity = new NotaFiscal();
        entity.setCnpjEmissor(dto.getCnpjEmissor());
        entity.setCnpjDestinatario(dto.getCnpjDestinatario());
        entity.setValor(dto.getValor());
        entity.setDataEmissao(dto.getDataEmissao());
        return entity;
    }

    public NotaFiscalResponseDTO toResponseDTO(NotaFiscal entity) {
        NotaFiscalResponseDTO dto = new NotaFiscalResponseDTO();
        dto.setId(entity.getId());
        dto.setCnpjEmissor(entity.getCnpjEmissor());
        dto.setCnpjDestinatario(entity.getCnpjDestinatario());
        dto.setValor(entity.getValor());
        dto.setDataEmissao(entity.getDataEmissao());
        return dto;
    }
}

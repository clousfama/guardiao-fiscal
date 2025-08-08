package br.gov.mg.sefaz.guardiaofiscal.controller;

import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalRequestDTO;
import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalResponseDTO;
import br.gov.mg.sefaz.guardiaofiscal.service.FiscalizacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // <-- Avisa que esta classe é um Controller REST
@RequestMapping("/api/v1/notas-fiscais") // <-- Define a URL base para todos os endpoints nesta classe
public class FiscalizacaoController {

    private final FiscalizacaoService fiscalizacaoService;

    public FiscalizacaoController(FiscalizacaoService fiscalizacaoService) {
        this.fiscalizacaoService = fiscalizacaoService;
    }

    @PostMapping // <-- Mapeia este método para requisições HTTP do tipo POST
    public ResponseEntity<NotaFiscalResponseDTO> criarNotaFiscal(@RequestBody NotaFiscalRequestDTO requestDTO) {
        NotaFiscalResponseDTO response = fiscalizacaoService.criarNotaFiscal(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

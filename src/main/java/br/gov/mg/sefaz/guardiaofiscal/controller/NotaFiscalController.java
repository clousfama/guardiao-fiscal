package br.gov.mg.sefaz.guardiaofiscal.controller;

import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalRequestDTO;
import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalResponseDTO;
import br.gov.mg.sefaz.guardiaofiscal.service.FiscalizacaoService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notas-fiscais") // Define o caminho base para todos os endpoints neste controller
@Slf4j
public class NotaFiscalController {

    private final FiscalizacaoService fiscalizacaoService;

    public NotaFiscalController(FiscalizacaoService fiscalizacaoService) {
        this.fiscalizacaoService = fiscalizacaoService;
    }

    @PostMapping
    public ResponseEntity<NotaFiscalResponseDTO> criarNotaFiscal(@Valid @RequestBody NotaFiscalRequestDTO requestDTO) {
        log.info("Recebida solicitação para criar nota fiscal: CNPJ Emissor={}, Valor={}", 
                requestDTO.getCnpjEmissor(), requestDTO.getValor());
        NotaFiscalResponseDTO responseDTO = fiscalizacaoService.criarNotaFiscal(requestDTO);
        log.info("Nota fiscal criada com sucesso: ID={}", responseDTO.getId());
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<NotaFiscalResponseDTO>> listarTodas() {
        List<NotaFiscalResponseDTO> notas = fiscalizacaoService.listarTodas();
        return ResponseEntity.ok(notas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotaFiscalResponseDTO> buscarPorId(@PathVariable Long id) {
        NotaFiscalResponseDTO nota = fiscalizacaoService.buscarPorId(id);
        return ResponseEntity.ok(nota);
    }
}

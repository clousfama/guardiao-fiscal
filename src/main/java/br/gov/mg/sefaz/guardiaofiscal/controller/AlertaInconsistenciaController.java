package br.gov.mg.sefaz.guardiaofiscal.controller;

import br.gov.mg.sefaz.guardiaofiscal.model.AlertaInconsistencia;
import br.gov.mg.sefaz.guardiaofiscal.service.AlertaInconsistenciaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/alertas")
public class AlertaInconsistenciaController {

    private final AlertaInconsistenciaService alertaService;

    public AlertaInconsistenciaController(AlertaInconsistenciaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    public ResponseEntity<List<AlertaInconsistencia>> listarTodos() {
        List<AlertaInconsistencia> alertas = alertaService.listarTodos();
        return ResponseEntity.ok(alertas);
    }
}

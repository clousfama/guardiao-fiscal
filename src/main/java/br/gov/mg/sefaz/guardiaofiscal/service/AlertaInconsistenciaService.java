package br.gov.mg.sefaz.guardiaofiscal.service;

import br.gov.mg.sefaz.guardiaofiscal.model.AlertaInconsistencia;
import br.gov.mg.sefaz.guardiaofiscal.repository.AlertaInconsistenciaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertaInconsistenciaService {

    private final AlertaInconsistenciaRepository alertaRepository;

    public AlertaInconsistenciaService(AlertaInconsistenciaRepository alertaRepository) {
        this.alertaRepository = alertaRepository;
    }

    public List<AlertaInconsistencia> listarTodos() {
        return alertaRepository.findAll();
    }
}

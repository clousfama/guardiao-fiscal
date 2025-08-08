package br.gov.mg.sefaz.guardiaofiscal.rules;

import br.gov.mg.sefaz.guardiaofiscal.model.AlertaInconsistencia;
import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import br.gov.mg.sefaz.guardiaofiscal.repository.AlertaInconsistenciaRepository;
import br.gov.mg.sefaz.guardiaofiscal.rules.strategy.RegraDeVerificacaoStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class MotorDeRegrasService {

    private final List<RegraDeVerificacaoStrategy> regras;
    private final AlertaInconsistenciaRepository alertaRepository;

    // A MÁGICA DA INJEÇÃO DE DEPENDÊNCIA DO SPRING!
    public MotorDeRegrasService(List<RegraDeVerificacaoStrategy> regras, AlertaInconsistenciaRepository alertaRepository) {
        this.regras = regras;
        this.alertaRepository = alertaRepository;
    }

    public void executar(NotaFiscal nota) {
        log.info(">>> INICIANDO MOTOR DE REGRAS PARA NOTA ID: {}", nota.getId());
        // Itera sobre cada "especialista" (cada regra)
        for (RegraDeVerificacaoStrategy regra : regras) {
            log.debug("--- Verificando regra: {}", regra.getClass().getSimpleName());
            // Executa a verificação
            regra.verificar(nota).ifPresent(motivo -> {
                // Se a regra retornou um motivo, um alerta é gerado!
                log.warn("!!! ALERTA GERADO: {}", motivo);
                AlertaInconsistencia alerta = new AlertaInconsistencia();
                alerta.setIdNotaFiscal(nota.getId());
                alerta.setMotivo(motivo);
                alerta.setDataHoraAlerta(LocalDateTime.now());
                alertaRepository.save(alerta);
            });
        }
        log.info("<<< FINALIZANDO MOTOR DE REGRAS");
    }
}

package br.gov.mg.sefaz.guardiaofiscal.rules.strategy;

import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import br.gov.mg.sefaz.guardiaofiscal.repository.NotaFiscalRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

@Component
public class VerificaMultiplasNotasEmissorCurtoPeriodoStrategy implements RegraDeVerificacaoStrategy {

    private final NotaFiscalRepository notaFiscalRepository;

    public VerificaMultiplasNotasEmissorCurtoPeriodoStrategy(NotaFiscalRepository notaFiscalRepository) {
        this.notaFiscalRepository = notaFiscalRepository;
    }

    @Override
    public Optional<String> verificar(NotaFiscal nota) {
        // Usando o método customizado que criamos no Repository
        long count = notaFiscalRepository.countByCnpjEmissorAndDataEmissaoBetween(
            nota.getCnpjEmissor(),
            nota.getDataEmissao(),
            nota.getDataEmissao()
        );

        // Se já existem 5 ou mais notas para este emissor hoje, gere um alerta.
        if (count > 5) {
            return Optional.of("Emissor " + nota.getCnpjEmissor() + " emitiu " + count + " notas no mesmo dia.");
        }
        return Optional.empty();
    }
}

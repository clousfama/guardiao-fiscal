package br.gov.mg.sefaz.guardiaofiscal.rules.strategy;

import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Optional;

@Component // <-- MUITO IMPORTANTE! Isso torna a regra um "bean" gerenciado pelo Spring.
public class VerificaValorAcimaDoLimiteStrategy implements RegraDeVerificacaoStrategy {

    private static final BigDecimal LIMITE_VALOR = new BigDecimal("50000.00");

    @Override
    public Optional<String> verificar(NotaFiscal nota) {
        if (nota.getValor().compareTo(LIMITE_VALOR) > 0) {
            return Optional.of("Valor da nota (R$ " + nota.getValor() + ") excede o limite de R$ " + LIMITE_VALOR);
        }
        return Optional.empty();
    }
}

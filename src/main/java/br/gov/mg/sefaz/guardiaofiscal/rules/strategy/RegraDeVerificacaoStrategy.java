package br.gov.mg.sefaz.guardiaofiscal.rules.strategy;

import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import java.util.Optional;

// O "contrato" que todo auditor especialista deve assinar.
public interface RegraDeVerificacaoStrategy {

    /**
     * Verifica uma regra de negócio específica na nota fiscal.
     * @param nota A nota fiscal a ser analisada.
     * @return Um Optional contendo a mensagem de inconsistência se a regra for violada,
     * ou um Optional vazio se estiver tudo OK.
     */
    Optional<String> verificar(NotaFiscal nota);
}

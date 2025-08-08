package br.gov.mg.sefaz.guardiaofiscal.repository;

import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotaFiscalRepository extends JpaRepository<NotaFiscal, Long> {

    long countByCnpjEmissorAndDataEmissaoBetween(String cnpjEmissor, java.time.LocalDate dataInicio, java.time.LocalDate dataFim);

}

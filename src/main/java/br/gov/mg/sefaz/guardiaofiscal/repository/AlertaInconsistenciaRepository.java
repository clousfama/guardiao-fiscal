package br.gov.mg.sefaz.guardiaofiscal.repository;

import br.gov.mg.sefaz.guardiaofiscal.model.AlertaInconsistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlertaInconsistenciaRepository extends JpaRepository<AlertaInconsistencia, Long> {
}

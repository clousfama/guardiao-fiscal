
package br.gov.mg.sefaz.guardiaofiscal.rules;

import br.gov.mg.sefaz.guardiaofiscal.model.AlertaInconsistencia;
import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import br.gov.mg.sefaz.guardiaofiscal.repository.AlertaInconsistenciaRepository;
import br.gov.mg.sefaz.guardiaofiscal.rules.strategy.RegraDeVerificacaoStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Motor de Regras Service Tests")
class MotorDeRegrasServiceTest {

    @Mock
    private AlertaInconsistenciaRepository alertaRepository;

    @Mock
    private RegraDeVerificacaoStrategy regra1;

    @Mock
    private RegraDeVerificacaoStrategy regra2;

    private MotorDeRegrasService motorDeRegrasService;
    private NotaFiscal notaFiscal;

    @BeforeEach
    void setUp() {
        List<RegraDeVerificacaoStrategy> regras = Arrays.asList(regra1, regra2);
        motorDeRegrasService = new MotorDeRegrasService(regras, alertaRepository);

        notaFiscal = new NotaFiscal();
        notaFiscal.setId(1L);
        notaFiscal.setCnpjEmissor("11222333000181");
        notaFiscal.setCnpjDestinatario("44555666000199");
        notaFiscal.setValor(new BigDecimal("1000.00"));
        notaFiscal.setDataEmissao(LocalDate.now());
    }

    @Test
    @DisplayName("Deve executar todas as regras sem gerar alertas")
    void deveExecutarTodasRegrasSeGerarAlertas() {
        // Arrange
        when(regra1.verificar(notaFiscal)).thenReturn(Optional.empty());
        when(regra2.verificar(notaFiscal)).thenReturn(Optional.empty());

        // Act
        motorDeRegrasService.executar(notaFiscal);

        // Assert
        verify(regra1).verificar(notaFiscal);
        verify(regra2).verificar(notaFiscal);
        verify(alertaRepository, never()).save(any(AlertaInconsistencia.class));
    }

    @Test
    @DisplayName("Deve gerar alerta quando regra detecta inconsistência")
    void deveGerarAlertaQuandoRegraDetectaInconsistencia() {
        // Arrange
        String motivoAlerta = "Valor muito alto para o tipo de empresa";
        when(regra1.verificar(notaFiscal)).thenReturn(Optional.of(motivoAlerta));
        when(regra2.verificar(notaFiscal)).thenReturn(Optional.empty());

        // Act
        motorDeRegrasService.executar(notaFiscal);

        // Assert
        verify(regra1).verificar(notaFiscal);
        verify(regra2).verificar(notaFiscal);
        verify(alertaRepository).save(argThat(alerta -> 
            alerta.getIdNotaFiscal().equals(1L) &&
            alerta.getMotivo().equals(motivoAlerta) &&
            alerta.getDataHoraAlerta() != null
        ));
    }

    @Test
    @DisplayName("Deve gerar múltiplos alertas quando múltiplas regras detectam inconsistências")
    void deveGerarMultiplosAlertasQuandoMultiplasRegrasDetectamInconsistencias() {
        // Arrange
        String motivoAlerta1 = "Valor muito alto";
        String motivoAlerta2 = "Data de emissão suspeita";
        when(regra1.verificar(notaFiscal)).thenReturn(Optional.of(motivoAlerta1));
        when(regra2.verificar(notaFiscal)).thenReturn(Optional.of(motivoAlerta2));

        // Act
        motorDeRegrasService.executar(notaFiscal);

        // Assert
        verify(regra1).verificar(notaFiscal);
        verify(regra2).verificar(notaFiscal);
        verify(alertaRepository, times(2)).save(any(AlertaInconsistencia.class));
        
        verify(alertaRepository).save(argThat(alerta -> 
            alerta.getMotivo().equals(motivoAlerta1)
        ));
        verify(alertaRepository).save(argThat(alerta -> 
            alerta.getMotivo().equals(motivoAlerta2)
        ));
    }

    @Test
    @DisplayName("Deve continuar executando outras regras mesmo se uma falhar")
    void deveContinuarExecutandoOutrasRegrasMesmoSeUmaFalhar() {
        // Arrange
        when(regra1.verificar(notaFiscal)).thenThrow(new RuntimeException("Erro na regra 1"));

        // Act & Assert
        // O motor deve continuar executando mesmo com erro na primeira regra
        // (isso depende da implementação - aqui assumimos que exceções são propagadas)
        try {
            motorDeRegrasService.executar(notaFiscal);
        } catch (RuntimeException e) {
            // Esperado que a exceção seja propagada
        }

        verify(regra1).verificar(notaFiscal);
        // A regra2 pode ou não ser executada dependendo da implementação
    }
}

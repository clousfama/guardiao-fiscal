
package br.gov.mg.sefaz.guardiaofiscal.service;

import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalRequestDTO;
import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalResponseDTO;
import br.gov.mg.sefaz.guardiaofiscal.mapper.NotaFiscalMapper;
import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import br.gov.mg.sefaz.guardiaofiscal.repository.NotaFiscalRepository;
import br.gov.mg.sefaz.guardiaofiscal.rules.MotorDeRegrasService;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Fiscalização Service Tests")
class FiscalizacaoServiceTest {

    @Mock
    private NotaFiscalRepository notaFiscalRepository;

    @Mock
    private NotaFiscalMapper notaFiscalMapper;

    @Mock
    private MotorDeRegrasService motorDeRegrasService;

    private FiscalizacaoService fiscalizacaoService;

    @BeforeEach
    void setUp() {
        fiscalizacaoService = new FiscalizacaoService(notaFiscalRepository, notaFiscalMapper, motorDeRegrasService);
    }

    @Test
    @DisplayName("Deve criar nota fiscal e executar motor de regras")
    void deveCriarNotaFiscalEExecutarMotorDeRegras() {
        // Arrange
        NotaFiscalRequestDTO requestDTO = new NotaFiscalRequestDTO();
        requestDTO.setCnpjEmissor("11222333000181");
        requestDTO.setCnpjDestinatario("44555666000199");
        requestDTO.setValor(new BigDecimal("1000.00"));
        requestDTO.setDataEmissao(LocalDate.now());

        NotaFiscal notaParaSalvar = new NotaFiscal();
        notaParaSalvar.setCnpjEmissor("11222333000181");
        notaParaSalvar.setCnpjDestinatario("44555666000199");
        notaParaSalvar.setValor(new BigDecimal("1000.00"));
        notaParaSalvar.setDataEmissao(LocalDate.now());

        NotaFiscal notaSalva = new NotaFiscal();
        notaSalva.setId(1L);
        notaSalva.setCnpjEmissor("11222333000181");
        notaSalva.setCnpjDestinatario("44555666000199");
        notaSalva.setValor(new BigDecimal("1000.00"));
        notaSalva.setDataEmissao(LocalDate.now());

        NotaFiscalResponseDTO responseDTO = new NotaFiscalResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setCnpjEmissor("11222333000181");
        responseDTO.setCnpjDestinatario("44555666000199");
        responseDTO.setValor(new BigDecimal("1000.00"));
        responseDTO.setDataEmissao(LocalDate.now());

        when(notaFiscalMapper.toEntity(requestDTO)).thenReturn(notaParaSalvar);
        when(notaFiscalRepository.save(notaParaSalvar)).thenReturn(notaSalva);
        when(notaFiscalMapper.toResponseDTO(notaSalva)).thenReturn(responseDTO);

        // Act
        NotaFiscalResponseDTO resultado = fiscalizacaoService.criarNotaFiscal(requestDTO);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("11222333000181", resultado.getCnpjEmissor());
        assertEquals("44555666000199", resultado.getCnpjDestinatario());
        assertEquals(new BigDecimal("1000.00"), resultado.getValor());

        verify(notaFiscalMapper).toEntity(requestDTO);
        verify(notaFiscalRepository).save(notaParaSalvar);
        verify(notaFiscalMapper).toResponseDTO(notaSalva);
        verify(motorDeRegrasService).executar(notaSalva);
    }

    @Test
    @DisplayName("Deve listar todas as notas fiscais")
    void deveListarTodasNotasFiscais() {
        // Arrange
        NotaFiscal nota1 = new NotaFiscal();
        nota1.setId(1L);
        nota1.setCnpjEmissor("11222333000181");
        nota1.setValor(new BigDecimal("1000.00"));

        NotaFiscal nota2 = new NotaFiscal();
        nota2.setId(2L);
        nota2.setCnpjEmissor("44555666000199");
        nota2.setValor(new BigDecimal("2000.00"));

        NotaFiscalResponseDTO response1 = new NotaFiscalResponseDTO();
        response1.setId(1L);
        response1.setCnpjEmissor("11222333000181");
        response1.setValor(new BigDecimal("1000.00"));

        NotaFiscalResponseDTO response2 = new NotaFiscalResponseDTO();
        response2.setId(2L);
        response2.setCnpjEmissor("44555666000199");
        response2.setValor(new BigDecimal("2000.00"));

        List<NotaFiscal> notas = Arrays.asList(nota1, nota2);
        when(notaFiscalRepository.findAll()).thenReturn(notas);
        when(notaFiscalMapper.toResponseDTO(nota1)).thenReturn(response1);
        when(notaFiscalMapper.toResponseDTO(nota2)).thenReturn(response2);

        // Act
        List<NotaFiscalResponseDTO> resultado = fiscalizacaoService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals(1L, resultado.get(0).getId());
        assertEquals(2L, resultado.get(1).getId());

        verify(notaFiscalRepository).findAll();
        verify(notaFiscalMapper).toResponseDTO(nota1);
        verify(notaFiscalMapper).toResponseDTO(nota2);
    }

    @Test
    @DisplayName("Deve buscar nota fiscal por ID")
    void deveBuscarNotaFiscalPorId() {
        // Arrange
        NotaFiscal nota = new NotaFiscal();
        nota.setId(1L);
        nota.setCnpjEmissor("11222333000181");
        nota.setValor(new BigDecimal("1000.00"));

        NotaFiscalResponseDTO response = new NotaFiscalResponseDTO();
        response.setId(1L);
        response.setCnpjEmissor("11222333000181");
        response.setValor(new BigDecimal("1000.00"));

        when(notaFiscalRepository.findById(1L)).thenReturn(Optional.of(nota));
        when(notaFiscalMapper.toResponseDTO(nota)).thenReturn(response);

        // Act
        NotaFiscalResponseDTO resultado = fiscalizacaoService.buscarPorId(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("11222333000181", resultado.getCnpjEmissor());

        verify(notaFiscalRepository).findById(1L);
        verify(notaFiscalMapper).toResponseDTO(nota);
    }

    @Test
    @DisplayName("Deve lançar exceção quando nota fiscal não encontrada")
    void deveLancarExcecaoQuandoNotaFiscalNaoEncontrada() {
        // Arrange
        when(notaFiscalRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            fiscalizacaoService.buscarPorId(999L);
        });

        verify(notaFiscalRepository).findById(999L);
    }
}

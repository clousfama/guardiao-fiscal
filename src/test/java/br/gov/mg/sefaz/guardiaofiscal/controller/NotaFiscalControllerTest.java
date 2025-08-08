
package br.gov.mg.sefaz.guardiaofiscal.controller;

import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalRequestDTO;
import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalResponseDTO;
import br.gov.mg.sefaz.guardiaofiscal.service.FiscalizacaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotaFiscalController.class)
@DisplayName("Nota Fiscal Controller Tests")
class NotaFiscalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FiscalizacaoService fiscalizacaoService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Deve criar nota fiscal com dados válidos")
    void deveCriarNotaFiscalComDadosValidos() throws Exception {
        // Arrange
        NotaFiscalRequestDTO requestDTO = new NotaFiscalRequestDTO();
        requestDTO.setCnpjEmissor("11222333000181");
        requestDTO.setCnpjDestinatario("44555666000199");
        requestDTO.setValor(new BigDecimal("1000.00"));
        requestDTO.setDataEmissao(LocalDate.now());

        NotaFiscalResponseDTO responseDTO = new NotaFiscalResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setCnpjEmissor("11222333000181");
        responseDTO.setCnpjDestinatario("44555666000199");
        responseDTO.setValor(new BigDecimal("1000.00"));
        responseDTO.setDataEmissao(LocalDate.now());

        when(fiscalizacaoService.criarNotaFiscal(any(NotaFiscalRequestDTO.class)))
            .thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/notas-fiscais")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.cnpjEmissor").value("11222333000181"))
                .andExpect(jsonPath("$.valor").value(1000.00));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Deve retornar erro de validação para CNPJ inválido")
    void deveRetornarErroValidacaoParaCnpjInvalido() throws Exception {
        // Arrange
        NotaFiscalRequestDTO requestDTO = new NotaFiscalRequestDTO();
        requestDTO.setCnpjEmissor("12345678901234"); // CNPJ inválido
        requestDTO.setCnpjDestinatario("44555666000199");
        requestDTO.setValor(new BigDecimal("1000.00"));
        requestDTO.setDataEmissao(LocalDate.now());

        // Act & Assert
        mockMvc.perform(post("/notas-fiscais")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.cnpjEmissor").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Deve retornar erro de validação para valor negativo")
    void deveRetornarErroValidacaoParaValorNegativo() throws Exception {
        // Arrange
        NotaFiscalRequestDTO requestDTO = new NotaFiscalRequestDTO();
        requestDTO.setCnpjEmissor("11222333000181");
        requestDTO.setCnpjDestinatario("44555666000199");
        requestDTO.setValor(new BigDecimal("-100.00")); // Valor negativo
        requestDTO.setDataEmissao(LocalDate.now());

        // Act & Assert
        mockMvc.perform(post("/notas-fiscais")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.valor").exists());
    }

    @Test
    @WithMockUser(roles = "AUDITOR")
    @DisplayName("Deve listar todas as notas fiscais")
    void deveListarTodasNotasFiscais() throws Exception {
        // Arrange
        NotaFiscalResponseDTO nota1 = new NotaFiscalResponseDTO();
        nota1.setId(1L);
        nota1.setCnpjEmissor("11222333000181");
        nota1.setValor(new BigDecimal("1000.00"));

        NotaFiscalResponseDTO nota2 = new NotaFiscalResponseDTO();
        nota2.setId(2L);
        nota2.setCnpjEmissor("44555666000199");
        nota2.setValor(new BigDecimal("2000.00"));

        List<NotaFiscalResponseDTO> notas = Arrays.asList(nota1, nota2);
        when(fiscalizacaoService.listarTodas()).thenReturn(notas);

        // Act & Assert
        mockMvc.perform(get("/notas-fiscais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L));
    }

    @Test
    @WithMockUser(roles = "AUDITOR")
    @DisplayName("Deve buscar nota fiscal por ID")
    void deveBuscarNotaFiscalPorId() throws Exception {
        // Arrange
        NotaFiscalResponseDTO responseDTO = new NotaFiscalResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setCnpjEmissor("11222333000181");
        responseDTO.setValor(new BigDecimal("1000.00"));

        when(fiscalizacaoService.buscarPorId(1L)).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(get("/notas-fiscais/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.cnpjEmissor").value("11222333000181"));
    }

    @Test
    @DisplayName("Deve retornar 401 para usuário não autenticado")
    void deveRetornar401ParaUsuarioNaoAutenticado() throws Exception {
        mockMvc.perform(get("/notas-fiscais"))
                .andExpect(status().isUnauthorized());
    }
}

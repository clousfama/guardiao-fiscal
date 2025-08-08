package br.gov.mg.sefaz.guardiaofiscal.service;

import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalRequestDTO;
import br.gov.mg.sefaz.guardiaofiscal.dto.NotaFiscalResponseDTO;
import br.gov.mg.sefaz.guardiaofiscal.mapper.NotaFiscalMapper;
import br.gov.mg.sefaz.guardiaofiscal.model.NotaFiscal;
import br.gov.mg.sefaz.guardiaofiscal.exception.RecursoNaoEncontradoException;
import br.gov.mg.sefaz.guardiaofiscal.repository.NotaFiscalRepository;
import br.gov.mg.sefaz.guardiaofiscal.rules.MotorDeRegrasService;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service // <-- Anotação que define esta classe como um Service (nossa Facade)
public class FiscalizacaoService {

    private final NotaFiscalRepository notaFiscalRepository;
    private final NotaFiscalMapper notaFiscalMapper;
    private final MotorDeRegrasService motorDeRegrasService;

    // Injeção de dependência via construtor (a melhor prática!)
    public FiscalizacaoService(NotaFiscalRepository notaFiscalRepository, NotaFiscalMapper notaFiscalMapper, MotorDeRegrasService motorDeRegrasService) {
        this.notaFiscalRepository = notaFiscalRepository;
        this.notaFiscalMapper = notaFiscalMapper;
        this.motorDeRegrasService = motorDeRegrasService;
    }

    public NotaFiscalResponseDTO criarNotaFiscal(NotaFiscalRequestDTO requestDTO) {
        // 1. Converte o "formulário" de requisição (DTO) em uma Entidade
        NotaFiscal notaFiscal = notaFiscalMapper.toEntity(requestDTO);

        // 2. Salva a Entidade no banco de dados usando o Repository
        NotaFiscal notaSalva = notaFiscalRepository.save(notaFiscal);

        // 3. Aciona o motor de regras para analisar a nota que acabamos de salvar.
        motorDeRegrasService.executar(notaSalva);

        // 4. Converte a Entidade salva (que agora tem um ID) de volta para um DTO de resposta
        return notaFiscalMapper.toResponseDTO(notaSalva);
    }

    public List<NotaFiscalResponseDTO> listarTodas() {
        return notaFiscalRepository.findAll()
                .stream()
                .map(notaFiscalMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public NotaFiscalResponseDTO buscarPorId(Long id) {
        NotaFiscal notaFiscal = notaFiscalRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Recurso com ID " + id + " não encontrado."));
        return notaFiscalMapper.toResponseDTO(notaFiscal);
    }
}

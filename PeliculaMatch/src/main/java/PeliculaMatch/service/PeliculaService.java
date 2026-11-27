package PeliculaMatch.service;

import PeliculaMatch.model.Aparelho;
import PeliculaMatch.repository.AparelhoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PeliculaService {

    private final AparelhoRepository aparelhoRepository;

    public PeliculaService(AparelhoRepository aparelhoRepository) {
        this.aparelhoRepository = aparelhoRepository;
    }

    public String consultarCompatibilidade(String modelo){
        return "consultando compatibilidade para: " + modelo;
    }

    public List<Aparelho> listaTodas(){
        return aparelhoRepository.findAll();
    }

    public Aparelho registrar(Aparelho aparelho){
        if (aparelhoRepository.existsByModeloAndMarca(aparelho.getModelo(), aparelho.getMarca())) {
            throw new IllegalArgumentException("Modelo já cadastrado");
        }
        return aparelhoRepository.save(aparelho);
    }
    @Transactional
    public Aparelho adicionarCompatibidade(Long id1, Long id2){
        Aparelho aparelho = aparelhoRepository.findById(id1)
                .orElseThrow(() -> new IllegalArgumentException("aparelho não encontrado com ID: " + id1));

        Aparelho aparelho2 = aparelhoRepository.findById(id2)
                .orElseThrow(() -> new IllegalArgumentException("Aparelho não encontrado com ID: " + id2));

        aparelho.getCompativeis().add(aparelho2);
        aparelhoRepository.save(aparelho);

        return aparelho;
    }



    @Transactional(readOnly = true)
    public List<Aparelho> buscarCompativeis(String modelo) {

        if (modelo == null || modelo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o modelo do aparelho"
            );
        }

        String pesquisa = modelo.trim();

        // Primeiro tenta encontrar o nome exato
        List<Aparelho> aparelhos =
                aparelhoRepository.findByModeloIgnoreCase(pesquisa);

        // Se não encontrar, tenta a pesquisa parcial
        if (aparelhos.isEmpty()) {
            aparelhos =
                    aparelhoRepository
                            .findByModeloContainingIgnoreCase(pesquisa);
        }

        if (aparelhos.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modelo não encontrado"
            );
        }

        if (aparelhos.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mais de um modelo encontrado. Informe o nome completo."
            );
        }

        Aparelho aparelho = aparelhos.get(0);

        return aparelhoRepository.buscarCompativeis(
                aparelho.getId()
        );
    }


    @Transactional(readOnly = true)
    public List<Aparelho> pesquisarModelos(String modelo) {

        if (modelo == null || modelo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe um modelo para pesquisar"
            );
        }

        return aparelhoRepository
                .findByModeloContainingIgnoreCase(modelo.trim());
    }


    @Transactional(readOnly = true)
    public List<Aparelho> buscarCompativeisPorId(Long id) {

        if (!aparelhoRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Aparelho não encontrado"
            );
        }

        return aparelhoRepository.buscarCompativeis(id);
    }


}


package PeliculaMatch.service;

import PeliculaMatch.model.Aparelho;
import PeliculaMatch.repository.AparelhoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}


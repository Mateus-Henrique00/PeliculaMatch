package PeliculaMatch.controller;

import PeliculaMatch.DTO.AparelhoResponse;
import PeliculaMatch.model.Aparelho;
import PeliculaMatch.repository.AparelhoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import PeliculaMatch.service.PeliculaService;

import java.util.List;

@RestController
@RequestMapping("/peliculas")
public class PeliculaController {

    private final PeliculaService peliculaService;
    private final AparelhoRepository aparelhoRepository;

    public PeliculaController(PeliculaService peliculaService, AparelhoRepository aparelhoRepository) {
        this.peliculaService = peliculaService;
        this.aparelhoRepository = aparelhoRepository;
    }

    @GetMapping("/teste")
    public String teste(){
      return "endpoint funcionando";
    }

    @GetMapping("/listarTodos")
    public List<Aparelho> listarTodos(){
        return peliculaService.listaTodas();
    }

    @PostMapping("/Cadastrar-modelo")
    public Aparelho RegistrarModelo(@RequestBody Aparelho aparelho){
        Aparelho aparelho1 = peliculaService.registrar(aparelho);
        return aparelho1;
    }

    @GetMapping("/Mostrar-Compatibilidade")
    public String mostrarCompativel(@RequestParam String modelo){
        return peliculaService.consultarCompatibilidade(modelo);
    }

    @PostMapping("{id1}/ADD-Conpatibilidade/{id2}")
    public Aparelho addCompativel(@PathVariable Long id1, @PathVariable Long id2 ){
        return peliculaService.adicionarCompatibidade(id1,id2);
    }



    @GetMapping("/compativeis")
    public ResponseEntity<List<AparelhoResponse>> buscarCompativeis(
            @RequestParam String modelo) {

        List<AparelhoResponse> resultado =
                peliculaService.buscarCompativeis(modelo)
                        .stream()
                        .map(aparelho -> new AparelhoResponse(
                                aparelho.getId(),
                                aparelho.getModelo(),
                                aparelho.getMarca()
                        ))
                        .toList();

        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/pesquisar")
    public ResponseEntity<List<AparelhoResponse>> pesquisarModelos(
            @RequestParam String modelo) {

        List<AparelhoResponse> resultado =
                peliculaService.pesquisarModelos(modelo)
                        .stream()
                        .map(aparelho -> new AparelhoResponse(
                                aparelho.getId(),
                                aparelho.getModelo(),
                                aparelho.getMarca()
                        ))
                        .toList();

        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/{id}/compativeis")
    public ResponseEntity<List<AparelhoResponse>> buscarCompativeisPorId(
            @PathVariable Long id) {

        List<AparelhoResponse> resultado = peliculaService
                .buscarCompativeisPorId(id)
                .stream()
                .map(aparelho -> new AparelhoResponse(
                        aparelho.getId(),
                        aparelho.getModelo(),
                        aparelho.getMarca()
                ))
                .toList();

        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/aparelhos")
    public List<AparelhoResponse> listarAparelhos(
            @RequestParam(required = false) String marca
    ) {
        List<Aparelho> aparelhos =
                marca == null || marca.isBlank()
                        ? aparelhoRepository.findAllByOrderByModeloAsc()
                        : aparelhoRepository
                        .findByMarcaIgnoreCaseOrderByModeloAsc(marca);

        return aparelhos.stream()
                .map(a -> new AparelhoResponse(
                        a.getId(),
                        a.getModelo(),
                        a.getMarca()
                ))
                .toList();
    }




}

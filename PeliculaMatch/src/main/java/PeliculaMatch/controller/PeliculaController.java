package PeliculaMatch.controller;

import PeliculaMatch.model.Aparelho;
import org.springframework.web.bind.annotation.*;
import PeliculaMatch.service.PeliculaService;

import java.util.List;

@RestController
@RequestMapping("/peliculas")
public class PeliculaController {

    private final PeliculaService peliculaService;

    public PeliculaController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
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
}

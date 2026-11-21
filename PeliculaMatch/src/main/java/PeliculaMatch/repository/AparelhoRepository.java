package PeliculaMatch.repository;

import PeliculaMatch.model.Aparelho;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AparelhoRepository extends JpaRepository<Aparelho, Long> {
    boolean existsByModeloAndMarca(String modelo, String marca);
}

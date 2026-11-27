package PeliculaMatch.repository;

import PeliculaMatch.model.Aparelho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AparelhoRepository extends JpaRepository<Aparelho, Long> {
    boolean existsByModeloAndMarca(String modelo, String marca);


    List<Aparelho> findByModeloIgnoreCase(String modelo);

    Optional<Aparelho> findByModeloIgnoreCaseAndMarcaIgnoreCase(String modelo, String marca);



    @Query("""
    SELECT DISTINCT a
    FROM Aparelho a
    WHERE a.id IN (
        SELECT c.id
        FROM Aparelho p
        JOIN p.compativeis c
        WHERE p.id = :id
    )
    OR a.id IN (
        SELECT p.id
        FROM Aparelho p
        JOIN p.compativeis c
        WHERE c.id = :id
    )
    """)
    List<Aparelho> buscarCompativeis(@Param("id") Long id);


    List<Aparelho> findByModeloContainingIgnoreCase(String pesquisa);


    List<Aparelho> findAllByOrderByModeloAsc();

    List<Aparelho> findByMarcaIgnoreCaseOrderByModeloAsc(
            String marca
    );

}

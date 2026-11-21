package PeliculaMatch.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Aparelho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String modelo;

    private String marca;

    @ManyToMany
    @JoinTable(
            name = "aparelhos_compativeis",
            joinColumns = @JoinColumn(name = "aparelho_id"),
            inverseJoinColumns = @JoinColumn(name = "compativel_id")

    )
    private Set<Aparelho> compativeis = new HashSet<>();

    public Aparelho() {
    }

    public Aparelho(String modelo, String marca) {
        this.modelo = modelo;
        this.marca = marca;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Long getId() {
        return id;
    }

    public Set<Aparelho> getCompativeis() {
        return compativeis;
    }

    public void setCompativeis(Set<Aparelho> compativeis) {
        this.compativeis = compativeis;
    }
}

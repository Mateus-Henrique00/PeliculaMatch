package PeliculaMatch.DTO;

public class AparelhoResponse {
    private Long id;

    private String modelo;

    private String marca;

    public AparelhoResponse(Long id, String modelo, String marca) {
        this.id = id;
        this.modelo = modelo;
        this.marca = marca;
    }

    public Long getId() {
        return id;
    }

    public String getModelo() {
        return modelo;
    }

    public String getMarca() {
        return marca;
    }
}

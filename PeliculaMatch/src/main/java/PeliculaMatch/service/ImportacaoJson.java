
package PeliculaMatch.service;

import PeliculaMatch.model.Aparelho;
import PeliculaMatch.repository.AparelhoRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ImportacaoJson {

    private final AparelhoRepository aparelhoRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    public ImportacaoJson(AparelhoRepository aparelhoRepository) {
        this.aparelhoRepository = aparelhoRepository;
    }

    // ETAPA 1: CADASTRAR APARELHOS
    @Transactional
    public void importarJson() throws IOException {

        JsonNode dados = carregarDados();

        List<Aparelho> existentes = aparelhoRepository.findAll();

        Set<String> chaves = existentes.stream()
                .map(a -> chave(a.getModelo(), a.getMarca()))
                .collect(Collectors.toSet());

        List<Aparelho> novos = new ArrayList<>();

        Iterator<Map.Entry<String, JsonNode>> marcas =
                dados.properties().iterator();

        while (marcas.hasNext()) {

            Map.Entry<String, JsonNode> entrada = marcas.next();
            String marca = entrada.getKey();

            for (JsonNode registro : entrada.getValue()) {

                if (!registro.isArray() || registro.size() < 2) {
                    continue;
                }

                String modelo = registro.get(0).asText().trim();

                if (modelo.isBlank()) {
                    continue;
                }

                String chave = chave(modelo, marca);

                if (chaves.add(chave)) {
                    novos.add(new Aparelho(modelo, marca));
                }
            }
        }

        aparelhoRepository.saveAll(novos);

        System.out.println("IMPORTAÇÃO DE APARELHOS FINALIZADA");
        System.out.println("Novos aparelhos: " + novos.size());
    }

    // ETAPA 2: IMPORTAR COMPATIBILIDADES
    @Transactional
    public void importarCompatibilidades() throws IOException {

        JsonNode dados = carregarDados();

        List<Aparelho> aparelhos = aparelhoRepository.findAll();

        Map<String, List<Aparelho>> porModelo = new HashMap<>();
        Map<String, Aparelho> porModeloEMarca = new HashMap<>();

        for (Aparelho aparelho : aparelhos) {

            String nome = normalizar(aparelho.getModelo());

            porModelo.computeIfAbsent(
                    nome, k -> new ArrayList<>()
            ).add(aparelho);

            porModeloEMarca.put(
                    chave(aparelho.getModelo(), aparelho.getMarca()),
                    aparelho
            );
        }

        int referencias = 0;
        int encontradas = 0;
        int naoEncontradas = 0;
        int ambiguas = 0;
        int relacoesCriadas = 0;

        Set<String> pendentes = new LinkedHashSet<>();

        Iterator<Map.Entry<String, JsonNode>> marcas =
                dados.properties().iterator();

        while (marcas.hasNext()) {

            Map.Entry<String, JsonNode> entrada = marcas.next();

            String marca = entrada.getKey();

            for (JsonNode registro : entrada.getValue()) {

                if (!registro.isArray() || registro.size() < 2) {
                    continue;
                }

                String modelo = registro.get(0).asText().trim();
                String textoCompativeis =
                        registro.get(1).asText().trim();

                if (modelo.isBlank() || textoCompativeis.isBlank()) {
                    continue;
                }

                Aparelho principal = porModeloEMarca.get(
                        chave(modelo, marca)
                );

                if (principal == null) {
                    System.out.println(
                            "PRINCIPAL NÃO ENCONTRADO: " + modelo
                    );
                    continue;
                }

                String[] nomes = textoCompativeis.split("\\s+-\\s+");

                for (String nomeOriginal : nomes) {

                    String nomeCompativel = nomeOriginal.trim();

                    if (nomeCompativel.isBlank()) {
                        continue;
                    }

                    referencias++;

                    List<Aparelho> candidatos = buscarCandidatos(
                            nomeCompativel,
                            marca,
                            porModelo,
                            porModeloEMarca
                    );

                    if (candidatos.isEmpty()) {

                        naoEncontradas++;

                        pendentes.add(
                                modelo + " -> " + nomeCompativel
                        );

                        continue;
                    }

                    if (candidatos.size() > 1) {

                        ambiguas++;

                        pendentes.add(
                                "AMBÍGUO: " + modelo
                                        + " -> " + nomeCompativel
                        );

                        continue;
                    }

                    Aparelho compativel = candidatos.get(0);

                    encontradas++;

                    if (principal.getId().equals(compativel.getId())) {
                        continue;
                    }

                    // Relacionamento nos dois sentidos
                    boolean primeiraDirecao =
                            principal.getCompativeis().add(compativel);

                    boolean segundaDirecao =
                            compativel.getCompativeis().add(principal);

                    if (primeiraDirecao) {
                        relacoesCriadas++;
                    }

                    if (segundaDirecao) {
                        relacoesCriadas++;
                    }
                }
            }
        }

        System.out.println();
        System.out.println("===== IMPORTAÇÃO FINALIZADA =====");
        System.out.println("Aparelhos carregados: " + aparelhos.size());
        System.out.println("Referências analisadas: " + referencias);
        System.out.println("Referências encontradas: " + encontradas);
        System.out.println("Não encontradas: " + naoEncontradas);
        System.out.println("Ambíguas: " + ambiguas);
        System.out.println("Relações direcionais adicionadas: "
                + relacoesCriadas);

        System.out.println();
        System.out.println("===== REFERÊNCIAS PENDENTES =====");

        pendentes.forEach(System.out::println);
    }

    // RESOLVE NOMES DE MODELOS

    private List<Aparelho> buscarCandidatos(
            String nome,
            String marca,
            Map<String, List<Aparelho>> porModelo,
            Map<String, Aparelho> porModeloEMarca
    ) {

        String normalizado = normalizar(nome);

        // 1. Busca exata na marca de origem
        Aparelho mesmaMarca = porModeloEMarca.get(
                chave(nome, marca)
        );

        if (mesmaMarca != null) {
            return List.of(mesmaMarca);
        }

        // 2. Busca exata entre todas as marcas
        List<Aparelho> exatos = porModelo.get(normalizado);

        if (exatos != null && !exatos.isEmpty()) {
            return exatos;
        }

        // 3. Reconhece abreviações Samsung
        if (marca.equalsIgnoreCase("samsung")
                && normalizado.matches("^[AMF]\\d.*")) {

            Aparelho samsung = porModeloEMarca.get(
                    chave("Samsung " + nome, marca)
            );

            if (samsung != null) {
                return List.of(samsung);
            }
        }

        // 4. Reconhece prefixos de fabricantes
        List<String> prefixos = switch (
                marca.toLowerCase(Locale.ROOT)
                ) {
            case "xiaomi" ->
                    List.of("Xiaomi ", "Redmi ", "Poco ");
            case "motorola" ->
                    List.of("Motorola ", "Moto ");
            case "samsung" ->
                    List.of("Samsung ");
            case "realme" ->
                    List.of("Realme ");
            case "apple" ->
                    List.of("iPhone ");
            default ->
                    List.of();
        };

        Set<Aparelho> candidatos = new LinkedHashSet<>();

        for (String prefixo : prefixos) {

            String prefixoNormalizado = normalizar(prefixo);

            if (normalizado.startsWith(prefixoNormalizado + " ")) {
                continue;
            }

            String nomeCompleto = prefixo + nome;

            List<Aparelho> encontrados = porModelo.get(
                    normalizar(nomeCompleto)
            );

            if (encontrados != null) {
                candidatos.addAll(encontrados);
            }
        }

        // 5. Remove apenas prefixos conhecidos para
        // comparar nomes, sem remover 4G, 5G, Pro ou Plus
        for (Aparelho aparelho : porModeloEMarca.values()) {

            String modeloBanco = normalizar(aparelho.getModelo());

            String simplificado = modeloBanco.replaceFirst(
                    "^(XIAOMI|SAMSUNG|MOTOROLA|REALME)\\s+",
                    ""
            );

            if (simplificado.equals(normalizado)) {
                candidatos.add(aparelho);
            }
        }

        return new ArrayList<>(candidatos);
    }


    // PADRONIZA NOMES
    private String normalizar(String texto) {

        if (texto == null) {
            return "";
        }

        String resultado = Normalizer.normalize(
                texto.trim(),
                Normalizer.Form.NFD
        );

        resultado = resultado.replaceAll("\\p{M}", "");

        return resultado
                .replaceAll("\\s+", " ")
                .toUpperCase(Locale.ROOT);
    }

    private String chave(String modelo, String marca) {
        return normalizar(marca) + "|" + normalizar(modelo);
    }

    // LEITURA CENTRALIZADA DO JSON
    private JsonNode carregarDados() throws IOException {

        ClassPathResource arquivo =
                new ClassPathResource("data/peliculas.json");

        try (InputStream input = arquivo.getInputStream()) {

            JsonNode raiz = mapper.readTree(input);
            JsonNode dados = raiz.path("data");

            if (!dados.isObject()) {
                throw new IllegalStateException(
                        "Estrutura 'data' inválida no JSON"
                );
            }

            return dados;
        }
    }
}

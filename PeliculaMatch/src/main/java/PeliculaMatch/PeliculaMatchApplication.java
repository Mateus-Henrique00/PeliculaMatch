package PeliculaMatch;

import PeliculaMatch.service.ImportacaoJson;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PeliculaMatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(PeliculaMatchApplication.class, args);


	}
	@Bean
	CommandLineRunner executarImportacao(ImportacaoJson importacaoJson) {
		return args -> importacaoJson.importarCompatibilidades();
	}
}

package org.sid.beneficiaireservice;

import org.sid.beneficiaireservice.entities.Beneficiaire;
import org.sid.beneficiaireservice.enums.BeneficiaireType;
import org.sid.beneficiaireservice.repositories.BeneficiaireRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.List;

@EnableDiscoveryClient
@SpringBootApplication
public class BeneficiaireServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BeneficiaireServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner seedDatabase(BeneficiaireRepository repository) {
		return args -> {
			if (repository.count() == 0) {
				List<Beneficiaire> samples = List.of(
						new Beneficiaire(null, "Dupont", "Claire", "MA123456789012345678901234", BeneficiaireType.PHYSIQUE),
						new Beneficiaire(null, "SaharaCom", "Support", "FR7630006000011234567890189", BeneficiaireType.MORALE),
						new Beneficiaire(null, "Diallo", "Moussa", "ES7620770024003102575766", BeneficiaireType.PHYSIQUE)
				);
				repository.saveAll(samples);
			}
		};
	}
}

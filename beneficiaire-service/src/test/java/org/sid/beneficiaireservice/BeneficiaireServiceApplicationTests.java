package org.sid.beneficiaireservice;

import org.junit.jupiter.api.Test;
import org.sid.beneficiaireservice.entities.Beneficiaire;
import org.sid.beneficiaireservice.enums.BeneficiaireType;
import org.sid.beneficiaireservice.repositories.BeneficiaireRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BeneficiaireServiceApplicationTests {

	@Autowired
	private BeneficiaireRepository repository;

	@Test
	void contextLoadsAndPersistsBeneficiaire() {
		Beneficiaire beneficiaire = new Beneficiaire(null, "Test", "User", "RIB0000000000001", BeneficiaireType.PHYSIQUE);
		Beneficiaire saved = repository.save(beneficiaire);

		assertThat(saved.getId()).isNotNull();
		assertThat(repository.findById(saved.getId())).isPresent();
	}
}

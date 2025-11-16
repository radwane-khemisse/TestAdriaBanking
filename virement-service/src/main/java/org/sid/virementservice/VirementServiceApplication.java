package org.sid.virementservice;

import org.sid.virementservice.entities.Virement;
import org.sid.virementservice.enums.VirementType;
import org.sid.virementservice.repositories.VirementRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@EnableDiscoveryClient
@SpringBootApplication
public class VirementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VirementServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedVirements(VirementRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                List<Virement> virements = List.of(
                        new Virement(null, 1L, "MA123456789012345678901234",
                                new BigDecimal("1200.00"), "Loyer Casablanca",
                                LocalDateTime.now().minusDays(2), VirementType.NORMAL),
                        new Virement(null, 2L, "FR7630006000011234567890189",
                                new BigDecimal("250.50"), "Frais de scolarité",
                                LocalDateTime.now().minusDays(1), VirementType.INSTANTANE),
                        new Virement(null, 3L, "ES7620770024003102575766",
                                new BigDecimal("89.99"), "Abonnement service cloud",
                                LocalDateTime.now(), VirementType.NORMAL)
                );
                repository.saveAll(virements);
            }
        };
    }
}

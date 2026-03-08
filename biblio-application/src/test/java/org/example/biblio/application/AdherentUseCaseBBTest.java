package org.example.biblio.application;

import org.example.biblio.application.stubs.InMemoryAdherentStub;
import org.example.biblio.domain.Adherent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AdherentUseCaseBBTest {

    private InMemoryAdherentStub adherentStub;
    private AdherentService adherentService;

    @BeforeEach
    void setUp() {
        adherentStub = new InMemoryAdherentStub();
        adherentService = new AdherentService(adherentStub);
    }

    @Test
    void shouldInscribeAdherentAdult() {
        // Act
        Adherent adherent = adherentService.inscrire("Alice", "alice@example.com", 25, null);

        // Assert
        assertThat(adherent.getId()).isNotNull();
        adherentStub.assertContainsAdherentWithEmail("alice@example.com");
    }

    @Test
    void shouldInscribeMinorWithValidParent() {
        // Arrange
        adherentStub.save(new Adherent("Parent", "parent@example.com", 40, null));

        // Act
        Adherent minor = adherentService.inscrire("Enfant", "enfant@example.com", 14, "parent@example.com");

        // Assert
        assertThat(minor.getId()).isNotNull();
        adherentStub.assertContainsAdherentWithEmail("enfant@example.com");
    }

    @Test
    void shouldThrowExceptionWhenMinorHasNoParent() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> 
            adherentService.inscrire("Petit Jean", "pj@email.com", 15, null)
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Un mineur doit être rattaché à un adulte responsable.");
    }
}

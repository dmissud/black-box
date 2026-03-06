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
    void shouldInscribeAdherent() {
        // Act
        Adherent adherent = adherentService.inscrire("Alice", "alice@example.com", 25);

        // Assert
        assertThat(adherent.getId()).isNotNull();
        adherentStub.assertContainsAdherentWithEmail("alice@example.com");
    }
}

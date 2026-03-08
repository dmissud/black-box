package org.example.biblio.application.ports.in;

import org.example.biblio.domain.Adherent;

import java.util.List;
import java.util.Optional;

public interface AdherentUseCase {
    Adherent inscrire(String nom, String email, int age, String emailParent);
    List<Adherent> findAll();
    Optional<Adherent> findById(Long id);
}

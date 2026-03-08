package org.example.biblio.domain.ports.out;

import org.example.biblio.domain.Adherent;

import java.util.List;
import java.util.Optional;

public interface AdherentPort {
    Adherent save(Adherent adherent);
    List<Adherent> findAll();
    Optional<Adherent> findById(Long id);
    Optional<Adherent> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Adherent> findByAdulteResponsableId(Long parentId);
}

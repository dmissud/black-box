package org.example.biblio.infrastructure.adapters.out.database;

import lombok.RequiredArgsConstructor;
import org.example.biblio.domain.Adherent;
import org.example.biblio.domain.ports.out.AdherentPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AdherentDatabaseAdapter implements AdherentPort {
    private final AdherentJpaRepository repository;

    @Override
    public Adherent save(Adherent adherent) {
        return repository.save(adherent);
    }

    @Override
    public List<Adherent> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Adherent> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Adherent> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public List<Adherent> findByAdulteResponsableId(Long parentId) {
        return repository.findByAdulteResponsableId(parentId);
    }
}

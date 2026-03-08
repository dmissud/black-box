package org.example.biblio.application.stubs;

import org.example.biblio.domain.Adherent;
import org.example.biblio.domain.ports.out.AdherentPort;

import java.util.*;

public class InMemoryAdherentStub implements AdherentPort {
    private final Map<Long, Adherent> adherents = new HashMap<>();
    private long idSequence = 1L;

    @Override
    public Adherent save(Adherent adherent) {
        if (adherent.getId() == null) {
            try {
                java.lang.reflect.Field idField = Adherent.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(adherent, idSequence++);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        adherents.put(adherent.getId(), adherent);
        return adherent;
    }

    @Override
    public List<Adherent> findAll() {
        return new ArrayList<>(adherents.values());
    }

    @Override
    public Optional<Adherent> findById(Long id) {
        return Optional.ofNullable(adherents.get(id));
    }

    @Override
    public Optional<Adherent> findByEmail(String email) {
        return adherents.values().stream()
                .filter(a -> a.getEmail().equals(email))
                .findFirst();
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public List<Adherent> findByAdulteResponsableId(Long parentId) {
        return adherents.values().stream()
                .filter(a -> a.getAdulteResponsable() != null && a.getAdulteResponsable().getId().equals(parentId))
                .toList();
    }

    // --- Méthodes de vérification pour les tests ---
    public void assertContainsAdherentWithEmail(String email) {
        if (!existsByEmail(email)) {
            throw new AssertionError("L'adhérent avec l'email " + email + " devrait exister dans le stub.");
        }
    }
}

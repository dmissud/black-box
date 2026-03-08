package org.example.biblio.infrastructure.adapters.out.database;

import org.example.biblio.domain.Adherent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdherentJpaRepository extends JpaRepository<Adherent, Long> {
    Optional<Adherent> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Adherent> findByAdulteResponsableId(Long parentId);
}

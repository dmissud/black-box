package org.example.biblio.infrastructure.adapters.out.database;

import org.example.biblio.domain.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoanJpaRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByBookId(Long bookId);
    List<Loan> findByAdherentId(Long adherentId);
    List<Loan> findByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(LocalDate date);
    boolean existsByAdherentIdAndDateRetourEffectiveIsNullAndDateRetourPrevueBefore(Long adherentId, LocalDate date);
}

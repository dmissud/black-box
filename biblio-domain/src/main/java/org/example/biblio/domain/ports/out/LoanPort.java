package org.example.biblio.domain.ports.out;

import org.example.biblio.domain.Loan;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanPort {
    Loan save(Loan loan);
    Optional<Loan> findById(Long id);
    List<Loan> findByBookId(Long bookId);
    List<Loan> findByAdherentId(Long adherentId);
    List<Loan> findByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(LocalDate date);
    boolean hasOverdueLoans(Long adherentId, LocalDate referenceDate);
}

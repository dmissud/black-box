package org.example.biblio.infrastructure.adapters.out.database;

import lombok.RequiredArgsConstructor;
import org.example.biblio.domain.Loan;
import org.example.biblio.domain.ports.out.LoanPort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LoanDatabaseAdapter implements LoanPort {
    private final LoanJpaRepository repository;

    @Override
    public Loan save(Loan loan) {
        return repository.save(loan);
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Loan> findByBookId(Long bookId) {
        return repository.findByBookId(bookId);
    }

    @Override
    public List<Loan> findByAdherentId(Long adherentId) {
        return repository.findByAdherentId(adherentId);
    }

    @Override
    public List<Loan> findByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(LocalDate date) {
        return repository.findByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(date);
    }

    @Override
    public boolean hasOverdueLoans(Long adherentId, LocalDate referenceDate) {
        return repository.existsByAdherentIdAndDateRetourEffectiveIsNullAndDateRetourPrevueBefore(adherentId, referenceDate);
    }
}

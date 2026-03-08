package org.example.biblio.application.stubs;

import org.example.biblio.domain.Loan;
import org.example.biblio.domain.ports.out.LoanPort;

import java.time.LocalDate;
import java.util.*;

public class InMemoryLoanStub implements LoanPort {
    private final Map<Long, Loan> loans = new HashMap<>();
    private long idSequence = 1L;

    @Override
    public Loan save(Loan loan) {
        if (loan.getId() == null) {
            try {
                java.lang.reflect.Field idField = Loan.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(loan, idSequence++);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        loans.put(loan.getId(), loan);
        return loan;
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return Optional.ofNullable(loans.get(id));
    }

    @Override
    public List<Loan> findByBookId(Long bookId) {
        return loans.values().stream()
                .filter(l -> l.getBook().getId().equals(bookId))
                .toList();
    }

    @Override
    public List<Loan> findByAdherentId(Long adherentId) {
        return loans.values().stream()
                .filter(l -> l.getAdherent().getId().equals(adherentId))
                .toList();
    }

    @Override
    public List<Loan> findByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(LocalDate date) {
        return loans.values().stream()
                .filter(l -> l.getDateRetourEffective() == null && l.getDateRetourPrevue().isBefore(date))
                .toList();
    }

    @Override
    public boolean hasOverdueLoans(Long adherentId, LocalDate referenceDate) {
        return loans.values().stream()
                .anyMatch(l -> l.getAdherent().getId().equals(adherentId) 
                            && l.getDateRetourEffective() == null 
                            && l.getDateRetourPrevue().isBefore(referenceDate));
    }

    // --- Méthodes de vérification pour les tests ---
    public void assertHasActiveLoan(Long adherentId, Long bookId) {
        boolean hasActive = findByAdherentId(adherentId).stream()
                .anyMatch(l -> l.getBook().getId().equals(bookId) && l.getDateRetourEffective() == null);
        if (!hasActive) {
            throw new AssertionError("L'adhérent " + adherentId + " devrait avoir un emprunt actif pour le livre " + bookId);
        }
    }

    public void assertLoanIsReturned(Long loanId) {
        Loan loan = loans.get(loanId);
        if (loan == null || loan.getDateRetourEffective() == null) {
            throw new AssertionError("L'emprunt " + loanId + " devrait être retourné.");
        }
    }
}

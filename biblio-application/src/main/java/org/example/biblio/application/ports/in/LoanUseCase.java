package org.example.biblio.application.ports.in;

import org.example.biblio.domain.Loan;

import java.time.LocalDate;
import java.util.List;

public interface LoanUseCase {
    Loan emprunter(Long adherentId, Long bookId);
    Loan emprunter(Long adherentId, Long bookId, LocalDate dateEmprunt);
    Loan retourner(Long loanId);
    List<Loan> getBookHistory(Long bookId);
    List<Loan> getAdherentHistory(Long adherentId);
    List<Loan> getOverdueLoans();
}

package org.example.biblio.application;

import lombok.RequiredArgsConstructor;
import org.example.biblio.application.ports.in.LoanUseCase;
import org.example.biblio.domain.Adherent;
import org.example.biblio.domain.ports.out.AdherentPort;
import org.example.biblio.domain.Book;
import org.example.biblio.domain.ports.out.BookPort;
import org.example.biblio.domain.Loan;
import org.example.biblio.domain.ports.out.LoanPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService implements LoanUseCase {
    private final LoanPort loanPort;
    private final AdherentPort adherentPort;
    private final BookPort bookPort;

    @Override
    @Transactional
    public Loan emprunter(Long adherentId, Long bookId) {
        return emprunter(adherentId, bookId, LocalDate.now());
    }

    @Override
    @Transactional
    public Loan emprunter(Long adherentId, Long bookId, LocalDate dateEmprunt) {
        Adherent adherent = adherentPort.findById(adherentId)
                .orElseThrow(() -> new IllegalArgumentException("Adhérent non trouvé."));
        Book book = bookPort.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Livre non trouvé."));
        
        if (!adherent.peutEmprunter(book)) {
            throw new IllegalArgumentException("Un mineur ne peut pas emprunter un livre pour adulte.");
        }

        java.util.List<Adherent> children = adherentPort.findByAdulteResponsableId(adherentId);
        for (Adherent child : children) {
            if (loanPort.hasOverdueLoans(child.getId(), dateEmprunt)) {
                throw new IllegalArgumentException("Emprunt refusé : un mineur à charge a un emprunt en retard.");
            }
        }

        Loan loan = new Loan(adherent, book, dateEmprunt);
        return loanPort.save(loan);
    }

    @Override
    @Transactional
    public Loan retourner(Long loanId) {
        Loan loan = loanPort.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Emprunt non trouvé."));
        loan.retourner(LocalDate.now());
        return loanPort.save(loan);
    }

    @Override
    public List<Loan> getBookHistory(Long bookId) {
        return loanPort.findByBookId(bookId);
    }

    @Override
    public List<Loan> getAdherentHistory(Long adherentId) {
        return loanPort.findByAdherentId(adherentId);
    }

    @Override
    public java.util.List<Loan> getOverdueLoans() {
        return loanPort.findByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(java.time.LocalDate.now());
    }
}

package org.example.biblio.application;

import org.example.biblio.application.stubs.InMemoryAdherentStub;
import org.example.biblio.application.stubs.InMemoryBookStub;
import org.example.biblio.application.stubs.InMemoryLoanStub;
import org.example.biblio.domain.Adherent;
import org.example.biblio.domain.Book;
import org.example.biblio.domain.Categorie;
import org.example.biblio.domain.Loan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoanUseCaseBBTest {

    private InMemoryLoanStub loanStub;
    private InMemoryAdherentStub adherentStub;
    private InMemoryBookStub bookStub;
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanStub = new InMemoryLoanStub();
        adherentStub = new InMemoryAdherentStub();
        bookStub = new InMemoryBookStub();
        loanService = new LoanService(loanStub, adherentStub, bookStub);
    }

    @Test
    void shouldRegisterLoanAndReturn() {
        // Arrange
        Adherent a = adherentStub.save(new Adherent("Bob", "bob@example.com", 30));
        Book b = bookStub.save(new Book("ISBN-1", "Titre", "Auteur", Categorie.TOUS_PUBLICS));

        // Act - Emprunter
        Loan loan = loanService.emprunter(a.getId(), b.getId());

        // Assert
        assertThat(loan.getId()).isNotNull();
        loanStub.assertHasActiveLoan(a.getId(), b.getId());

        // Act - Retourner
        loanService.retourner(loan.getId());

        // Assert
        loanStub.assertLoanIsReturned(loan.getId());
    }
}

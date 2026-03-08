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

    @Test
    void shouldThrowExceptionWhenMinorBorrowsAdultBook() {
        // Arrange : Stub initialization with Adulte, Mineur, and Book ADULTE
        Adherent parent = adherentStub.save(new Adherent("Parent", "parent@example.com", 45));
        Adherent minor = adherentStub.save(new Adherent("Enfant", "enfant@example.com", 14, parent));
        Book adultBook = bookStub.save(new Book("ISBN-18", "Titre Adulte", "Auteur", Categorie.ADULTE));

        // Act & Assert
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> 
            loanService.emprunter(minor.getId(), adultBook.getId())
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Un mineur ne peut pas emprunter un livre pour adulte.");
    }

    @Test
    void shouldThrowExceptionWhenAdultBorrowsButChildHasOverdueLoan() {
        // Arrange
        Adherent parent = adherentStub.save(new Adherent("Parent", "parent@example.com", 45));
        Adherent minor = adherentStub.save(new Adherent("Enfant", "enfant@example.com", 14, parent));
        Book b = bookStub.save(new Book("ISBN-20", "Titre", "Auteur", Categorie.TOUS_PUBLICS));
        Book b2 = bookStub.save(new Book("ISBN-21", "Titre2", "Auteur", Categorie.TOUS_PUBLICS));

        // Create an overdue loan for the child
        Loan overdueLoan = new Loan(minor, b2, java.time.LocalDate.now().minusDays(30)); 
        loanStub.save(overdueLoan);

        // Act & Assert
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> 
            loanService.emprunter(parent.getId(), b.getId())
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Emprunt refusé : un mineur à charge a un emprunt en retard.");
    }
}

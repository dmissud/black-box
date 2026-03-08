package org.example.biblio;

import lombok.RequiredArgsConstructor;
import org.example.biblio.application.ports.in.AdherentUseCase;
import org.example.biblio.application.ports.in.BookUseCase;
import org.example.biblio.application.ports.in.LoanUseCase;
import org.example.biblio.domain.Adherent;
import org.example.biblio.domain.Book;
import org.example.biblio.domain.Categorie;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AdherentUseCase adherentUseCase;
    private final BookUseCase bookUseCase;
    private final LoanUseCase loanUseCase;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Seeding data...");

        // 1. Adherents
        Adherent a1 = adherentUseCase.inscrire("Alice", "alice@example.com", 20, null);
        Adherent a2 = adherentUseCase.inscrire("Bob", "bob@example.com", 30, null);

        // 2. Books
        Book b1 = bookUseCase.ajouterLivre("ISBN-1", "Introduction to TDD", "Kent Beck", Categorie.TOUS_PUBLICS);
        Book b2 = bookUseCase.ajouterLivre("ISBN-2", "Domain Driven Design", "Eric Evans", Categorie.ADULTE);
        Book b3 = bookUseCase.ajouterLivre("ISBN-3", "Clean Code", "Uncle Bob", Categorie.TOUS_PUBLICS);

        // 3. Initial Loans
        loanUseCase.emprunter(a1.getId(), b1.getId()); // Emprunt en cours (normal)
        loanUseCase.emprunter(a2.getId(), b2.getId(), LocalDate.now().minusWeeks(3)); // Emprunt EN RETARD (prévu il y a 1 semaine)

        System.out.println("Data seeding completed.");
    }
}

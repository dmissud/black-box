package org.example.biblio.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Adherent adherent;

    @ManyToOne
    private Book book;

    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;

    public Loan(Adherent adherent, Book book, LocalDate dateEmprunt) {
        if (!book.isDisponible()) {
            throw new IllegalStateException("Le livre est déjà emprunté.");
        }
        this.adherent = adherent;
        this.book = book;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateEmprunt.plusWeeks(2);
        book.setDisponible(false);
    }

    public void retourner(LocalDate dateRetour) {
        this.dateRetourEffective = dateRetour;
        this.book.setDisponible(true);
    }
}

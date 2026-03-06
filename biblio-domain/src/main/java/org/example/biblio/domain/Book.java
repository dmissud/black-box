package org.example.biblio.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String isbn;
    private String titre;
    private String auteur;
    private boolean disponible = true;

    public Book(String isbn, String titre, String auteur) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("L'ISBN est obligatoire.");
        }
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}

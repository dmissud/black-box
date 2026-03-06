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
public class Adherent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String email;
    private int age;

    public Adherent(String nom, String email, int age) {
        validate(nom, email, age);
        this.nom = nom;
        this.email = email;
        this.age = age;
    }

    private void validate(String nom, String email, int age) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("L'email est invalide.");
        }
        if (age < 18) {
            throw new IllegalArgumentException("L'adhérent doit être majeur pour une inscription standard.");
        }
    }
}

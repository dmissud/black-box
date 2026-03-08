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
    private Adherent adulteResponsable;

    public Adherent(String nom, String email, int age) {
        this(nom, email, age, null);
    }

    public Adherent(String nom, String email, int age, Adherent adulteResponsable) {
        validate(nom, email, age, adulteResponsable);
        this.nom = nom;
        this.email = email;
        this.age = age;
        this.adulteResponsable = adulteResponsable;
    }

    private void validate(String nom, String email, int age, Adherent adulteResponsable) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("L'email est invalide.");
        }
        if (age < 18 && adulteResponsable == null) {
            throw new IllegalArgumentException("Un mineur doit être rattaché à un adulte responsable.");
        }
        if (adulteResponsable != null && adulteResponsable.getAge() < 18) {
            throw new IllegalArgumentException("L'adulte responsable doit être majeur.");
        }
    }

    public boolean peutEmprunter(Book livre) {
        if (this.age < 18 && livre.getCategorie() == Categorie.ADULTE) {
            return false;
        }
        return true;
    }
}

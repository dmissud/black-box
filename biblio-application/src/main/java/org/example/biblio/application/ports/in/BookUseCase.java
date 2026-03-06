package org.example.biblio.application.ports.in;

import org.example.biblio.domain.Book;
import org.example.biblio.domain.Categorie;

import java.util.List;
import java.util.Optional;

public interface BookUseCase {
    Book ajouterLivre(String isbn, String titre, String auteur, Categorie categorie);
    List<Book> findAll();
    List<Book> search(String query);
    Optional<Book> findById(Long id);
}

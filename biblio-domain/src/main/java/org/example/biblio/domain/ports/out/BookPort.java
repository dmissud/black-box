package org.example.biblio.domain.ports.out;

import org.example.biblio.domain.Book;

import java.util.List;
import java.util.Optional;

public interface BookPort {
    Book save(Book book);
    List<Book> findAll();
    Optional<Book> findById(Long id);
    boolean existsByIsbn(String isbn);
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByTitreContainingIgnoreCaseOrAuteurContainingIgnoreCase(String titre, String auteur);
}

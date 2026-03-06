package org.example.biblio.infrastructure.adapters.out.database;

import lombok.RequiredArgsConstructor;
import org.example.biblio.domain.Book;
import org.example.biblio.domain.ports.out.BookPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BookDatabaseAdapter implements BookPort {
    private final BookJpaRepository repository;

    @Override
    public Book save(Book book) {
        return repository.save(book);
    }

    @Override
    public List<Book> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        return repository.existsByIsbn(isbn);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return repository.findByIsbn(isbn);
    }

    @Override
    public List<Book> findByTitreContainingIgnoreCaseOrAuteurContainingIgnoreCase(String titre, String auteur) {
        return repository.findByTitreContainingIgnoreCaseOrAuteurContainingIgnoreCase(titre, auteur);
    }
}

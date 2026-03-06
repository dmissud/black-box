package org.example.biblio.application.stubs;

import org.example.biblio.domain.Book;
import org.example.biblio.domain.ports.out.BookPort;

import java.util.*;

public class InMemoryBookStub implements BookPort {
    private final Map<Long, Book> books = new HashMap<>();
    private long idSequence = 1L;

    @Override
    public Book save(Book book) {
        if (book.getId() == null) {
            try {
                java.lang.reflect.Field idField = Book.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(book, idSequence++);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        books.put(book.getId(), book);
        return book;
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        return findByIsbn(isbn).isPresent();
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return books.values().stream()
                .filter(b -> b.getIsbn().equals(isbn))
                .findFirst();
    }

    @Override
    public List<Book> findByTitreContainingIgnoreCaseOrAuteurContainingIgnoreCase(String titre, String auteur) {
        return books.values().stream()
                .filter(b -> b.getTitre().toLowerCase().contains(titre.toLowerCase()) ||
                             b.getAuteur().toLowerCase().contains(auteur.toLowerCase()))
                .toList();
    }

    // --- Méthodes de vérification pour les tests ---
    public void assertContainsBookWithIsbn(String isbn) {
        if (!existsByIsbn(isbn)) {
            throw new AssertionError("Le livre avec l'ISBN " + isbn + " devrait exister dans le stub.");
        }
    }
}

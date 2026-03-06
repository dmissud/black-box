package org.example.biblio.application;

import lombok.RequiredArgsConstructor;
import org.example.biblio.application.ports.in.BookUseCase;
import org.example.biblio.domain.Book;
import org.example.biblio.domain.Categorie;
import org.example.biblio.domain.ports.out.BookPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookService implements BookUseCase {
    private final BookPort bookPort;

    @Override
    @Transactional
    public Book ajouterLivre(String isbn, String titre, String auteur, Categorie categorie) {
        if (bookPort.existsByIsbn(isbn)) {
            throw new IllegalArgumentException("ISBN déjà présent");
        }
        Book book = new Book(isbn, titre, auteur, categorie);
        return bookPort.save(book);
    }

    @Override
    public List<Book> findAll() {
        return bookPort.findAll();
    }

    @Override
    public List<Book> search(String query) {
        return bookPort.findByTitreContainingIgnoreCaseOrAuteurContainingIgnoreCase(query, query);
    }

    @Override
    public Optional<Book> findById(Long id) {
        return bookPort.findById(id);
    }
}

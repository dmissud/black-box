package org.example.biblio.application;

import org.example.biblio.application.stubs.InMemoryBookStub;
import org.example.biblio.domain.Book;
import org.example.biblio.domain.Categorie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookUseCaseBBTest {

    private InMemoryBookStub bookStub;
    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookStub = new InMemoryBookStub();
        bookService = new BookService(bookStub);
    }

    @Test
    void shouldAddBook() {
        // Act
        Book book = bookService.ajouterLivre("ISBN-123", "TDD en Java", "Auteur X", Categorie.TOUS_PUBLICS);

        // Assert
        assertThat(book.getId()).isNotNull();
        bookStub.assertContainsBookWithIsbn("ISBN-123");
    }

    @Test
    void shouldThrowExceptionIfIsbnExists() {
        // Arrange
        bookService.ajouterLivre("ISBN-123", "TDD en Java", "Auteur X", Categorie.TOUS_PUBLICS);

        // Act & Assert
        assertThatThrownBy(() -> bookService.ajouterLivre("ISBN-123", "Autre Livre", "Autre Auteur", Categorie.TOUS_PUBLICS))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

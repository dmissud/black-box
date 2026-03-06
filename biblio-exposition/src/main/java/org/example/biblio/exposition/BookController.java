package org.example.biblio.exposition;

import lombok.RequiredArgsConstructor;
import org.example.biblio.application.ports.in.BookUseCase;
import org.example.biblio.application.ports.in.LoanUseCase;
import org.example.biblio.domain.Book;
import org.example.biblio.domain.Categorie;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {
    private final BookUseCase bookUseCase;
    private final LoanUseCase loanUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book ajouter(@RequestBody BookRequest request) {
        return bookUseCase.ajouterLivre(request.getIsbn(), request.getTitre(), request.getAuteur(), request.getCategorie());
    }

    @GetMapping
    public java.util.List<Book> findAll() {
        return bookUseCase.findAll();
    }

    @GetMapping("/search")
    public java.util.List<Book> search(@RequestParam String query) {
        return bookUseCase.search(query);
    }

    @GetMapping("/{id}")
    public Book findById(@PathVariable Long id) {
        return bookUseCase.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Livre non trouvé"));
    }

    @GetMapping("/{id}/history")
    public java.util.List<org.example.biblio.domain.Loan> getHistory(@PathVariable Long id) {
        return loanUseCase.getBookHistory(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgumentException(IllegalArgumentException e) {
        return e.getMessage();
    }

    @lombok.Data
    public static class BookRequest {
        private String isbn;
        private String titre;
        private String auteur;
        private Categorie categorie;
    }
}

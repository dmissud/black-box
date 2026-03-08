package org.example.biblio.exposition;

import lombok.RequiredArgsConstructor;
import org.example.biblio.application.ports.in.AdherentUseCase;
import org.example.biblio.application.ports.in.LoanUseCase;
import org.example.biblio.domain.Adherent;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/adherents")
@RequiredArgsConstructor
public class AdherentController {
    private final AdherentUseCase adherentUseCase;
    private final LoanUseCase loanUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Adherent inscrire(@RequestBody AdherentRequest request) {
        return adherentUseCase.inscrire(request.getNom(), request.getEmail(), request.getAge(), request.getEmailParent());
    }

    @GetMapping
    public java.util.List<Adherent> findAll() {
        return adherentUseCase.findAll();
    }

    @GetMapping("/{id}")
    public Adherent findById(@PathVariable Long id) {
        return adherentUseCase.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Adhérent non trouvé"));
    }

    @GetMapping("/{id}/history")
    public java.util.List<org.example.biblio.domain.Loan> getHistory(@PathVariable Long id) {
        return loanUseCase.getAdherentHistory(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgumentException(IllegalArgumentException e) {
        return e.getMessage();
    }

    @lombok.Data
    public static class AdherentRequest {
        private String nom;
        private String email;
        private int age;
        private String emailParent;
    }
}

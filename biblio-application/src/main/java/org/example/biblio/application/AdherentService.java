package org.example.biblio.application;

import lombok.RequiredArgsConstructor;
import org.example.biblio.application.ports.in.AdherentUseCase;
import org.example.biblio.domain.Adherent;
import org.example.biblio.domain.ports.out.AdherentPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdherentService implements AdherentUseCase {
    private final AdherentPort adherentPort;

    @Override
    @Transactional
    public Adherent inscrire(String nom, String email, int age) {
        Adherent adherent = new Adherent(nom, email, age);
        return adherentPort.save(adherent);
    }

    @Override
    public List<Adherent> findAll() {
        return adherentPort.findAll();
    }

    @Override
    public Optional<Adherent> findById(Long id) {
        return adherentPort.findById(id);
    }
}

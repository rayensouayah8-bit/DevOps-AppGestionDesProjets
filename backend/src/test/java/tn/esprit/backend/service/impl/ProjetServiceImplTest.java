package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetServiceImpl service;

    @Test
    void add_retourneLObjetEnregistre() {
        Projet nouveau = new Projet();
        Projet enregistre = new Projet();
        enregistre.setId(1L);
        when(projetRepository.save(nouveau)).thenReturn(enregistre);

        assertSame(enregistre, service.addProjet(nouveau));
    }

    @Test
    void update_enregistreLaNouvelleValeur() {
        Projet projet = new Projet();
        projet.setId(1L);
        projet.setSujet("nouvelle valeur");
        when(projetRepository.save(projet)).thenReturn(projet);

        Projet resultat = service.updateProjet(projet);

        assertEquals("nouvelle valeur", resultat.getSujet());
        verify(projetRepository).save(projet);
    }

    @Test
    void delete_supprimeParId() {
        service.deleteProjet(5L);

        verify(projetRepository).deleteById(5L);
    }

    @Test
    void getById_retourneLObjetTrouve() {
        Projet projet = new Projet();
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));

        assertSame(projet, service.getProjetById(1L));
    }

    @Test
    void getById_retourneNullSiAbsent() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getProjetById(99L));
    }

    @Test
    void getAll_retourneToutLeContenu() {
        List<Projet> liste = List.of(new Projet(), new Projet());
        when(projetRepository.findAll()).thenReturn(liste);

        assertEquals(liste, service.getAllProjets());
    }
}

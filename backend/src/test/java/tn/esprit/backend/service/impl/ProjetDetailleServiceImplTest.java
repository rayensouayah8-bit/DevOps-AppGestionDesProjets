package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    private ProjetDetailleRepository projetDetailleRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetDetailleServiceImpl service;

    @Test
    void add_retourneLObjetEnregistre() {
        ProjetDetaille nouveau = new ProjetDetaille();
        ProjetDetaille enregistre = new ProjetDetaille();
        enregistre.setId(1L);
        when(projetDetailleRepository.save(nouveau)).thenReturn(enregistre);

        assertSame(enregistre, service.addProjetDetaille(nouveau));
    }

    @Test
    void update_enregistreLaNouvelleValeur() {
        ProjetDetaille projetDetaille = new ProjetDetaille();
        projetDetaille.setId(1L);
        projetDetaille.setDescription("nouvelle valeur");
        when(projetDetailleRepository.save(projetDetaille)).thenReturn(projetDetaille);

        ProjetDetaille resultat = service.updateProjetDetaille(projetDetaille);

        assertEquals("nouvelle valeur", resultat.getDescription());
        verify(projetDetailleRepository).save(projetDetaille);
    }

    @Test
    void delete_supprimeParId() {
        service.deleteProjetDetaille(5L);

        verify(projetDetailleRepository).deleteById(5L);
    }

    @Test
    void getById_retourneLObjetTrouve() {
        ProjetDetaille projetDetaille = new ProjetDetaille();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(projetDetaille));

        assertSame(projetDetaille, service.getProjetDetailleById(1L));
    }

    @Test
    void getById_retourneNullSiAbsent() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getProjetDetailleById(99L));
    }

    @Test
    void getAll_retourneToutLeContenu() {
        List<ProjetDetaille> liste = List.of(new ProjetDetaille(), new ProjetDetaille());
        when(projetDetailleRepository.findAll()).thenReturn(liste);

        assertEquals(liste, service.getAllProjetsDetailles());
    }

    @Test
    void getProjetDetaillesByProjet_filtreParProjet() {
        List<ProjetDetaille> liste = List.of(new ProjetDetaille());
        when(projetDetailleRepository.findByProjetId(3L)).thenReturn(liste);

        assertEquals(liste, service.getProjetDetaillesByProjet(3L));
    }

    @Test
    void assignProjetDetailleToProjet_lieLeDetailAuProjet() {
        ProjetDetaille projetDetaille = new ProjetDetaille();
        Projet projet = new Projet();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(projetDetaille));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(projetDetaille)).thenReturn(projetDetaille);

        assertSame(projet, service.assignProjetDetailleToProjet(1L, 2L).getProjet());
    }
}

package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeServiceImpl service;

    @Test
    void add_retourneLObjetEnregistre() {
        Equipe nouveau = new Equipe();
        Equipe enregistre = new Equipe();
        enregistre.setId(1L);
        when(equipeRepository.save(nouveau)).thenReturn(enregistre);

        assertSame(enregistre, service.addEquipe(nouveau));
    }

    @Test
    void update_enregistreLaNouvelleValeur() {
        Equipe equipe = new Equipe();
        equipe.setId(1L);
        equipe.setNom("nouvelle valeur");
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = service.updateEquipe(equipe);

        assertEquals("nouvelle valeur", resultat.getNom());
        verify(equipeRepository).save(equipe);
    }

    @Test
    void delete_supprimeParId() {
        service.deleteEquipe(5L);

        verify(equipeRepository).deleteById(5L);
    }

    @Test
    void getById_retourneLObjetTrouve() {
        Equipe equipe = new Equipe();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));

        assertSame(equipe, service.getEquipeById(1L));
    }

    @Test
    void getById_retourneNullSiAbsent() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getEquipeById(99L));
    }

    @Test
    void getAll_retourneToutLeContenu() {
        List<Equipe> liste = List.of(new Equipe(), new Equipe());
        when(equipeRepository.findAll()).thenReturn(liste);

        assertEquals(liste, service.getAllEquipes());
    }

    @Test
    void getEquipesByEntreprise_filtreParEntreprise() {
        List<Equipe> liste = List.of(new Equipe());
        when(equipeRepository.findByEntrepriseId(3L)).thenReturn(liste);

        assertEquals(liste, service.getEquipesByEntreprise(3L));
    }

    @Test
    void assignEquipeToEntreprise_lieLEquipeALEntreprise() {
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertSame(entreprise, service.assignEquipeToEntreprise(1L, 2L).getEntreprise());
    }

    @Test
    void assignEquipeToProjet_ajouteLeProjetALEquipe() {
        Equipe equipe = new Equipe();
        Projet projet = new Projet();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(4L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        List<Projet> projets = service.assignEquipeToProjet(1L, 4L).getProjets();

        assertEquals(1, projets.size());
        assertSame(projet, projets.get(0));
    }
}

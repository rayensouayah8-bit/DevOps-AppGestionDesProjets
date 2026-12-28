package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl service;

    @Test
    void add_retourneLObjetEnregistre() {
        Entreprise nouveau = new Entreprise();
        Entreprise enregistre = new Entreprise();
        enregistre.setId(1L);
        when(entrepriseRepository.save(nouveau)).thenReturn(enregistre);

        assertSame(enregistre, service.addEntreprise(nouveau));
    }

    @Test
    void update_enregistreLaNouvelleValeur() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(1L);
        entreprise.setNom("nouvelle valeur");
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        Entreprise resultat = service.updateEntreprise(entreprise);

        assertEquals("nouvelle valeur", resultat.getNom());
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void delete_supprimeParId() {
        service.deleteEntreprise(5L);

        verify(entrepriseRepository).deleteById(5L);
    }

    @Test
    void getById_retourneLObjetTrouve() {
        Entreprise entreprise = new Entreprise();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));

        assertSame(entreprise, service.getEntrepriseById(1L));
    }

    @Test
    void getById_retourneNullSiAbsent() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getEntrepriseById(99L));
    }

    @Test
    void getAll_retourneToutLeContenu() {
        List<Entreprise> liste = List.of(new Entreprise(), new Entreprise());
        when(entrepriseRepository.findAll()).thenReturn(liste);

        assertEquals(liste, service.getAllEntreprises());
    }
}

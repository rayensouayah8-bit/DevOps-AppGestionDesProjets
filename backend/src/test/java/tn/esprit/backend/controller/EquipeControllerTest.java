package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EquipeController.class)
class EquipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IEquipeService service;

    private static Equipe equipe() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(5L);
        entreprise.setNom("Esprit");
        Equipe equipe = new Equipe();
        equipe.setId(1L);
        equipe.setNom("Equipe A");
        equipe.setSpecialite("Java");
        equipe.setEntreprise(entreprise);
        return equipe;
    }

    @Test
    void add_gardeLEntrepriseChoisie() throws Exception {
        when(service.addEquipe(any())).thenReturn(equipe());

        mockMvc.perform(post("/equipe/add").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Equipe A\",\"specialite\":\"Java\",\"entreprise\":{\"id\":5,\"nom\":\"Esprit\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.entreprise.id").value(5));

        ArgumentCaptor<Equipe> recu = ArgumentCaptor.forClass(Equipe.class);
        verify(service).addEquipe(recu.capture());
        assertEquals("Equipe A", recu.getValue().getNom());
        assertEquals("Java", recu.getValue().getSpecialite());
        assertEquals(5L, recu.getValue().getEntreprise().getId());
        assertEquals("Esprit", recu.getValue().getEntreprise().getNom());
    }

    @Test
    void update_accepteUneEquipeSansEntreprise() throws Exception {
        when(service.updateEquipe(any())).thenReturn(equipe());

        mockMvc.perform(put("/equipe/update").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Equipe A\",\"specialite\":\"Java\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<Equipe> recu = ArgumentCaptor.forClass(Equipe.class);
        verify(service).updateEquipe(recu.capture());
        assertEquals(1L, recu.getValue().getId());
        assertNull(recu.getValue().getEntreprise());
    }

    @Test
    void delete_appelleLeService() throws Exception {
        mockMvc.perform(delete("/equipe/delete/1")).andExpect(status().isOk());

        verify(service).deleteEquipe(1L);
    }

    @Test
    void get_retourneLEquipe() throws Exception {
        when(service.getEquipeById(1L)).thenReturn(equipe());

        mockMvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Equipe A"));
    }

    @Test
    void all_retourneLaListe() throws Exception {
        when(service.getAllEquipes()).thenReturn(List.of(equipe()));

        mockMvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void byEntreprise_retourneLaListe() throws Exception {
        when(service.getEquipesByEntreprise(5L)).thenReturn(List.of(equipe()));

        mockMvc.perform(get("/equipe/by-entreprise/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void assignEntreprise_transmetLesDeuxIds() throws Exception {
        when(service.assignEquipeToEntreprise(1L, 5L)).thenReturn(equipe());

        mockMvc.perform(put("/equipe/assign-entreprise/1/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void assignProjet_transmetLesDeuxIds() throws Exception {
        when(service.assignEquipeToProjet(1L, 7L)).thenReturn(equipe());

        mockMvc.perform(put("/equipe/assign-projet/1/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}

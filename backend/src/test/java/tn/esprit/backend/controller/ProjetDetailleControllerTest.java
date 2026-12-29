package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjetDetailleController.class)
class ProjetDetailleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IProjetDetailleService service;

    private static ProjetDetaille detaille() {
        ProjetDetaille detaille = new ProjetDetaille();
        detaille.setId(1L);
        detaille.setDescription("API REST");
        detaille.setDateDebut(LocalDate.of(2026, 1, 15));
        return detaille;
    }

    @Test
    void add_transmetLesChampsRecus() throws Exception {
        when(service.addProjetDetaille(any())).thenReturn(detaille());

        mockMvc.perform(post("/projet-detaille/add").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"API REST\",\"technologie\":\"Spring\",\"coutProvisoire\":1500.5,"
                                + "\"dateDebut\":\"2026-01-15\",\"projet\":{\"id\":7}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.dateDebut").value("2026-01-15"));

        ArgumentCaptor<ProjetDetaille> recu = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(service).addProjetDetaille(recu.capture());
        assertEquals("API REST", recu.getValue().getDescription());
        assertEquals("Spring", recu.getValue().getTechnologie());
        assertEquals(1500.5, recu.getValue().getCoutProvisoire());
        assertEquals(LocalDate.of(2026, 1, 15), recu.getValue().getDateDebut());
    }

    @Test
    void update_transmetLId() throws Exception {
        when(service.updateProjetDetaille(any())).thenReturn(detaille());

        mockMvc.perform(put("/projet-detaille/update").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"description\":\"API REST\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<ProjetDetaille> recu = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(service).updateProjetDetaille(recu.capture());
        assertEquals(1L, recu.getValue().getId());
        assertEquals("API REST", recu.getValue().getDescription());
    }

    @Test
    void delete_appelleLeService() throws Exception {
        mockMvc.perform(delete("/projet-detaille/delete/1")).andExpect(status().isOk());

        verify(service).deleteProjetDetaille(1L);
    }

    @Test
    void get_retourneLeDetail() throws Exception {
        when(service.getProjetDetailleById(1L)).thenReturn(detaille());

        mockMvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("API REST"));
    }

    @Test
    void all_retourneLaListe() throws Exception {
        when(service.getAllProjetsDetailles()).thenReturn(List.of(detaille()));

        mockMvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void byProjet_retourneLaListe() throws Exception {
        when(service.getProjetDetaillesByProjet(7L)).thenReturn(List.of(detaille()));

        mockMvc.perform(get("/projet-detaille/by-projet/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void assignProjet_transmetLesDeuxIds() throws Exception {
        when(service.assignProjetDetailleToProjet(1L, 7L)).thenReturn(detaille());

        mockMvc.perform(put("/projet-detaille/assign-projet/1/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}

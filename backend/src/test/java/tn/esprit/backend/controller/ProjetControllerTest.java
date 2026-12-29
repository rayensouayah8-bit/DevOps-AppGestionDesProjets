package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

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

@WebMvcTest(ProjetController.class)
class ProjetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IProjetService service;

    private static Projet projet() {
        Projet projet = new Projet();
        projet.setId(1L);
        projet.setSujet("DevOps");
        return projet;
    }

    @Test
    void add_transmetLesChampsRecus() throws Exception {
        when(service.addProjet(any())).thenReturn(projet());

        mockMvc.perform(post("/projet/add").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"DevOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("DevOps"));

        ArgumentCaptor<Projet> recu = ArgumentCaptor.forClass(Projet.class);
        verify(service).addProjet(recu.capture());
        assertEquals("DevOps", recu.getValue().getSujet());
    }

    @Test
    void update_transmetLId() throws Exception {
        when(service.updateProjet(any())).thenReturn(projet());

        mockMvc.perform(put("/projet/update").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"sujet\":\"DevOps\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<Projet> recu = ArgumentCaptor.forClass(Projet.class);
        verify(service).updateProjet(recu.capture());
        assertEquals(1L, recu.getValue().getId());
        assertEquals("DevOps", recu.getValue().getSujet());
    }

    @Test
    void delete_appelleLeService() throws Exception {
        mockMvc.perform(delete("/projet/delete/1")).andExpect(status().isOk());

        verify(service).deleteProjet(1L);
    }

    @Test
    void get_retourneLeProjet() throws Exception {
        when(service.getProjetById(1L)).thenReturn(projet());

        mockMvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("DevOps"));
    }

    @Test
    void all_retourneLaListe() throws Exception {
        when(service.getAllProjets()).thenReturn(List.of(projet()));

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}

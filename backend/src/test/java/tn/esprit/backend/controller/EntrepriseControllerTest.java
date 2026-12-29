package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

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

@WebMvcTest(EntrepriseController.class)
class EntrepriseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IEntrepriseService service;

    private static Entreprise entreprise() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(1L);
        entreprise.setNom("Esprit");
        entreprise.setAdresse("Ariana");
        return entreprise;
    }

    @Test
    void add_transmetLesChampsRecus() throws Exception {
        when(service.addEntreprise(any())).thenReturn(entreprise());

        mockMvc.perform(post("/entreprise/add").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Esprit\",\"adresse\":\"Ariana\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Esprit"))
                .andExpect(jsonPath("$.adresse").value("Ariana"));

        ArgumentCaptor<Entreprise> recu = ArgumentCaptor.forClass(Entreprise.class);
        verify(service).addEntreprise(recu.capture());
        assertEquals("Esprit", recu.getValue().getNom());
        assertEquals("Ariana", recu.getValue().getAdresse());
    }

    @Test
    void update_transmetLId() throws Exception {
        when(service.updateEntreprise(any())).thenReturn(entreprise());

        mockMvc.perform(put("/entreprise/update").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Esprit\",\"adresse\":\"Ariana\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<Entreprise> recu = ArgumentCaptor.forClass(Entreprise.class);
        verify(service).updateEntreprise(recu.capture());
        assertEquals(1L, recu.getValue().getId());
        assertEquals("Esprit", recu.getValue().getNom());
    }

    @Test
    void delete_appelleLeService() throws Exception {
        mockMvc.perform(delete("/entreprise/delete/1")).andExpect(status().isOk());

        verify(service).deleteEntreprise(1L);
    }

    @Test
    void get_retourneLEntreprise() throws Exception {
        when(service.getEntrepriseById(1L)).thenReturn(entreprise());

        mockMvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit"));
    }

    @Test
    void all_retourneLaListe() throws Exception {
        when(service.getAllEntreprises()).thenReturn(List.of(entreprise()));

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}

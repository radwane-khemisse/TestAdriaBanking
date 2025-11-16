package org.sid.beneficiaireservice.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.sid.beneficiaireservice.dto.BeneficiaireRequest;
import org.sid.beneficiaireservice.entities.Beneficiaire;
import org.sid.beneficiaireservice.enums.BeneficiaireType;
import org.sid.beneficiaireservice.services.BeneficiaireService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = BeneficiaireController.class)
class BeneficiaireControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BeneficiaireService beneficiaireService;

    @Test
    void shouldReturnBeneficiaires() throws Exception {
        List<Beneficiaire> data = List.of(
                new Beneficiaire(1L, "Diallo", "Moussa", "RIB1111111111", BeneficiaireType.PHYSIQUE),
                new Beneficiaire(2L, "MarocTelecom", "Support", "RIB2222222222", BeneficiaireType.MORALE)
        );
        when(beneficiaireService.findAll(any())).thenReturn(data);

        mockMvc.perform(get("/beneficiaires"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nom").value("Diallo"));
    }

    @Test
    void shouldCreateBeneficiaire() throws Exception {
        Beneficiaire toReturn = new Beneficiaire(5L, "Dupont", "Claire", "RIB3333333333", BeneficiaireType.PHYSIQUE);
        when(beneficiaireService.create(any(BeneficiaireRequest.class))).thenReturn(toReturn);

        BeneficiaireRequest request = new BeneficiaireRequest("Dupont", "Claire", "RIB3333333333", BeneficiaireType.PHYSIQUE);

        mockMvc.perform(post("/beneficiaires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5L))
                .andExpect(jsonPath("$.type").value(BeneficiaireType.PHYSIQUE.name()));
    }
}

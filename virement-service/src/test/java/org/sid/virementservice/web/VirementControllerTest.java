package org.sid.virementservice.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.sid.virementservice.dto.VirementRequest;
import org.sid.virementservice.entities.Virement;
import org.sid.virementservice.enums.VirementType;
import org.sid.virementservice.services.VirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = VirementController.class)
class VirementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VirementService virementService;

    @Test
    void shouldListVirements() throws Exception {
        List<Virement> virements = List.of(
                new Virement(1L, 1L, "RIB111", new BigDecimal("150.00"), "Loyer",
                        LocalDateTime.now(), VirementType.NORMAL),
                new Virement(2L, 2L, "RIB222", new BigDecimal("50.00"), "Courses",
                        LocalDateTime.now(), VirementType.INSTANTANE)
        );
        when(virementService.findAll()).thenReturn(virements);

        mockMvc.perform(get("/virements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].description").value("Loyer"));
    }

    @Test
    void shouldCreateVirement() throws Exception {
        VirementRequest request = new VirementRequest(
                10L,
                "RIB3333333333",
                new BigDecimal("500.00"),
                "Test virement",
                LocalDateTime.now(),
                VirementType.INSTANTANE
        );
        Virement created = new Virement(10L, request.beneficiaireId(), request.sourceRib(),
                request.montant(), request.description(), request.dateVirement(), request.type());

        when(virementService.create(any(VirementRequest.class))).thenReturn(created);

        mockMvc.perform(post("/virements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.type").value(VirementType.INSTANTANE.name()));
    }
}

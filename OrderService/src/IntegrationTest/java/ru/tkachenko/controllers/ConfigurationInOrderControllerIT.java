package ru.tkachenko.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.tkachenko.application.controllers.ConfigurationInOrderController;
import ru.tkachenko.application.security.SecurityConfig;
import ru.tkachenko.businesslogic.services.ConfigurationInOrderService;
import ru.tkachenko.dto.configuration.ConfigurationInOrderResponseDTO;

import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(ConfigurationInOrderController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("integrationTest")
public class ConfigurationInOrderControllerIT {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private ConfigurationInOrderService configurationInOrderService;

    @Test
    void givenId_whenGet_thenStatus200AndConfigurationResponseReturned() throws Exception{
        UUID id = UUID.randomUUID();

        ConfigurationInOrderResponseDTO responseDTO = ConfigurationInOrderResponseDTO
                .builder()
                .id(id)
                .build();

        when(configurationInOrderService.getByID(id)).thenReturn(responseDTO);

        mockMvc.perform(get("/configurations/{id}", id)
                .with(jwt().authorities(
                        new SimpleGrantedAuthority("ROLE_USER")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void givenIdWithoutAuthorize_whenGet_thenStatus403() throws Exception{
        UUID id = UUID.randomUUID();

        ConfigurationInOrderResponseDTO responseDTO = ConfigurationInOrderResponseDTO
                .builder()
                .id(id)
                .build();

        when(configurationInOrderService.getByID(id)).thenReturn(responseDTO);

        mockMvc.perform(get("/configurations/{id}", id)
                .with(jwt()))
                .andExpect(status().isForbidden());
    }

    @Test
    void givenIdWithoutWarehouseAdminRole_whenGet_thenStatus401() throws Exception{
        UUID id = UUID.randomUUID();

        ConfigurationInOrderResponseDTO responseDTO = ConfigurationInOrderResponseDTO
                .builder()
                .id(id)
                .build();

        when(configurationInOrderService.getByID(id)).thenReturn(responseDTO);

        mockMvc.perform(get("/configurations/{id}", id)
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_WAREHOUSE_ADMIN")
                        )))
                .andExpect(status().isForbidden());
    }


}

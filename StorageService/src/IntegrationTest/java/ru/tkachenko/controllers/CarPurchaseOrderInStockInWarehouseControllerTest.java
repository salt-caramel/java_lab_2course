package ru.tkachenko.controllers;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.tkachenko.application.controllers.CarPurchaseOrderInStockInWarehouseController;
import ru.tkachenko.application.security.SecurityConfig;
import ru.tkachenko.businesslogic.services.AssemblyCarPurchaseOrderInStockService;
import ru.tkachenko.dto.assemblycarpurchaseorderinstock.AssemblyCarPurchaseOrderInStockCoreResponseDTO;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(CarPurchaseOrderInStockInWarehouseController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("integrationTest")
public class CarPurchaseOrderInStockInWarehouseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private AssemblyCarPurchaseOrderInStockService assemblyCarPurchaseOrderInStockService;

    @Test
    void givenId_whenGetOrder_thenStatus200AndOrderReturned() throws Exception{
        UUID id = UUID.randomUUID();
        AssemblyCarPurchaseOrderInStockCoreResponseDTO responseDTO = AssemblyCarPurchaseOrderInStockCoreResponseDTO.builder()
                .id(id)
                .build();

        when(assemblyCarPurchaseOrderInStockService.getById(id)).thenReturn(responseDTO);

        mockMvc.perform(get("/orders_in_stock/{id}", id)
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_WAREHOUSE_ADMIN")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));

    }

    @Test
    void givenPageable_whenGetAllOrders_thenStatus200AndPageReturned() throws Exception{
        UUID id = UUID.randomUUID();
        AssemblyCarPurchaseOrderInStockCoreResponseDTO responseDTO = AssemblyCarPurchaseOrderInStockCoreResponseDTO.builder()
                .id(id)
                .build();

        Page<AssemblyCarPurchaseOrderInStockCoreResponseDTO> page = new PageImpl<>(List.of(responseDTO), PageRequest.of(0, 10), 1);

        when(assemblyCarPurchaseOrderInStockService.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/orders_in_stock", id)
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_MANAGER")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id.toString()));

    }

    @Test
    void givenId_whenDeleteOrder_thenStatus204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/orders_in_stock/{id}", id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void givenId_whenReadyForIssue_thenStatus200() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/orders_in_stock/{id}/readyForIssue", id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WAREHOUSE_ADMIN"))))
                .andExpect(status().isOk());
    }



}

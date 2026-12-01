package com.movlud.demo_project;


import com.movlud.demo_project.dto.ProductResponseDTO;
import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import org.springframework.http.MediaType;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    //============================================

    @Test
    void getById_shouldReturn200_whenProductExists() throws Exception{

        // Arrange
        ProductResponseDTO productResponseDTO = new ProductResponseDTO();
        productResponseDTO.setName("Laptop");

        when (productService.getProductDTOById(1L))
                .thenReturn(productResponseDTO);

        // Act + Assert
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk());
    }

    //===========================================

    @Test
    void getById_shouldReturn404_whenProductDoesNotExist() throws Exception {

        // Arrange
        when(productService.getProductDTOById(99L))
                .thenThrow(new ResourceNotFoundException("Product not found: 99"));

        // Act + Assert
        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound());
    }

    //==============================================

    @Test
    void create_shouldReturn400_whenProductIsInvalid() throws Exception {

        // Arrange
        String invalidProductJson = """
            {
                "name": "",
                "price": -10
            }
            """;

        // Act + Assert
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidProductJson))
                .andExpect(status().isBadRequest());
    }

}

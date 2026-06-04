package com.example.product;

import com.example.product.dto.ProductDTO;
import com.example.product.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void testCreateProduct() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Producto Test");
        productDTO.setDescription("Descripción de prueba");
        productDTO.setPrice(new BigDecimal("99.99"));
        productDTO.setStock(10);
        productDTO.setCategory("Electrónica");

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Producto Test"))
                .andExpect(jsonPath("$.price").value(99.99));
    }

    @Test
    void testGetAllProducts() throws Exception {
        // Crear un producto primero
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Producto 1");
        productDTO.setPrice(new BigDecimal("50.00"));
        productDTO.setStock(5);

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDTO)));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Producto 1"));
    }

    @Test
    void testGetProductById() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Producto Individual");
        productDTO.setPrice(new BigDecimal("25.00"));
        productDTO.setStock(3);

        String response = mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Producto Individual"));
    }

    @Test
    void testUpdateProduct() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Producto a Actualizar");
        productDTO.setPrice(new BigDecimal("30.00"));
        productDTO.setStock(7);

        String response = mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        ProductDTO updateDTO = new ProductDTO();
        updateDTO.setName("Producto Actualizado");
        updateDTO.setPrice(new BigDecimal("45.00"));
        updateDTO.setStock(15);

        mockMvc.perform(put("/api/products/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Producto Actualizado"))
                .andExpect(jsonPath("$.price").value(45.00));
    }

    @Test
    void testDeleteProduct() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Producto a Eliminar");
        productDTO.setPrice(new BigDecimal("20.00"));
        productDTO.setStock(2);

        String response = mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(delete("/api/products/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSearchProductsByName() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Laptop Gaming");
        productDTO.setPrice(new BigDecimal("1200.00"));
        productDTO.setStock(5);

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDTO)));

        mockMvc.perform(get("/api/products/search").param("name", "Laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Laptop Gaming"));
    }

    @Test
    void testValidationFailure() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName(""); // Nombre vacío debe fallar
        productDTO.setPrice(new BigDecimal("-10.00")); // Precio negativo debe fallar

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isBadRequest());
    }
}

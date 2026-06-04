package com.example.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    private String description;

    @Positive(message = "El precio debe ser mayor a cero")
    private BigDecimal price;

    private Integer stock;

    private String category;
}

package dev.pallavi.productcatalogservice.dto;

import dev.pallavi.productcatalogservice.model.Category;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductDto {

    private Long id;

    private String name;

    private BigDecimal price;

    private String description;

    private String imageUrl;

    private CategoryDto category;
}

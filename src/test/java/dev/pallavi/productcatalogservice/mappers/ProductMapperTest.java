package dev.pallavi.productcatalogservice.mappers;

import dev.pallavi.productcatalogservice.dto.ProductDto;
import dev.pallavi.productcatalogservice.model.Category;
import dev.pallavi.productcatalogservice.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ProductMapperTest {

    Product product;

    @BeforeEach
    public void setup(){
        System.out.println("setup running");
        product = new Product();
    }

    @Test
    public void testWhenValidEntity_thenReturnValidDto(){
        System.out.println("Test 1");
        //Arrange
        ProductMapper mapper = new ProductMapper();
        Category category = new Category();
        category.setName("beauty");

        product.setId(1L);
        product.setName("Mascara");
        product.setPrice(new BigDecimal("9.99"));
        product.setCategory(category);

        ProductDto dto = mapper.toDto(product);

        assertEquals(dto.getId(), 1L);
        assertEquals(dto.getName(), "Mascara");
        assertEquals(dto.getPrice(),new BigDecimal("9.99"));
        assertEquals(dto.getCategory().getName(), "beauty");

    }

    @Test
    public void whenCategoryNotMapped_thenIsNull(){
        System.out.println("Test 2");
        ProductMapper mapper = new ProductMapper();
        product.setName("Mascara");
        ProductDto dto = mapper.toDto(product);

        //If assert is not written, test always passes
        assertNull(dto.getCategory());
    }

}

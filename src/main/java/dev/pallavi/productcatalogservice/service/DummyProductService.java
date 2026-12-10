package dev.pallavi.productcatalogservice.service;


import dev.pallavi.productcatalogservice.dto.DummyJsonProductDto;
import dev.pallavi.productcatalogservice.dto.DummyJsonProductListDto;
import dev.pallavi.productcatalogservice.dto.ProductDto;
import dev.pallavi.productcatalogservice.model.Category;
import dev.pallavi.productcatalogservice.model.Product;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class DummyProductService implements IProductService {

    //Rest Template
    //Rest Client
    //Feign Client

    private RestTemplate restTemplate;

    public DummyProductService(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    @Override
    public Product getProductById(Long id){

        try {
            ResponseEntity<DummyJsonProductDto> response = restTemplate.getForEntity("https://dummyjson.com/products/{id}",
                    DummyJsonProductDto.class,
                    id);
            if(response.getStatusCode().is2xxSuccessful() && response.hasBody()){
                return from(response.getBody());
            }
            return null;
        }
        catch (HttpClientErrorException.NotFound e) {
            return null;
        }

    }

    @Override
    public Product createProduct(ProductDto productDto) {
        return null;
    }

    @Override
    public boolean deleteProductById(Long id) {
        return false;
    }

    @Override
    public List<Product> getAllProducts(){
        ResponseEntity<DummyJsonProductListDto> response = restTemplate
                .getForEntity("https://dummyjson.com/products", DummyJsonProductListDto.class);

        List<Product> products = new ArrayList<>();
        for(DummyJsonProductDto dto : response.getBody().getProducts()){
            products.add(from(dto));
        }

    return products;
    }

    @Override
    public Page<Product> getProductsInPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return null;
    }

    private Product from(DummyJsonProductDto dto){
        Product product = new Product();
        product.setId(dto.getId());
        product.setName(dto.getTitle());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setImageUrl(dto.getThumbnail());

        Category category = new Category();
        category.setName(dto.getCategory());
        product.setCategory(category);
        return product;

    }

}

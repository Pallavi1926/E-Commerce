package dev.pallavi.productcatalogservice.controller;

import dev.pallavi.productcatalogservice.dto.CategoryDto;
import dev.pallavi.productcatalogservice.dto.ProductDto;
import dev.pallavi.productcatalogservice.dto.ProductPitchDto;
import dev.pallavi.productcatalogservice.mappers.ProductMapper;
import dev.pallavi.productcatalogservice.model.Product;
import dev.pallavi.productcatalogservice.service.IProductService;
import dev.pallavi.productcatalogservice.service.PitchService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {


    private final IProductService productService;
    private final PitchService pitchService;
    private final IProductService supplierService;
    private final ProductMapper productMapper;

    public ProductController(IProductService productService,
                             PitchService pitchService, @Qualifier("dummyProductService") IProductService supplierService, ProductMapper productMapper) {
        this.productService = productService;
        this.pitchService = pitchService;
        this.supplierService = supplierService;
        this.productMapper = productMapper;
    }

    // API to get all products
    @GetMapping
    List<ProductDto> getAllProducts(){

        List<Product> products = productService.getAllProducts();
        List<ProductDto> productDtos = new ArrayList<>();
        for (Product product : products) {
            productDtos.add(productMapper.toDto(product));
        }
        return productDtos;
    }

    @GetMapping("/{id}")
    ResponseEntity<ProductDto> getProductId(@PathVariable("id") Long id){
        if(id < 0){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Product product = productService.getProductById(id);
        if(product == null){
            return new ResponseEntity<>((HttpHeaders) null,HttpStatus.NOT_FOUND);

        }
        return new ResponseEntity<>(from(product),HttpStatus.OK);
    }
    private ProductDto from(Product product){
        ProductDto dto = new ProductDto();
        //dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setImageUrl(product.getImageUrl());

        if(product.getCategory() != null){
            CategoryDto categoryDto = new CategoryDto();
            //categoryDto.setId(product.getCategory().getId());
            categoryDto.setName(product.getCategory().getName());
            categoryDto.setDescription(product.getCategory().getDescription());
            dto.setCategory(categoryDto);

        }
        return dto;
    }

    @GetMapping("/{id}/pitch")
    public ResponseEntity<ProductPitchDto> generatePitch(@PathVariable Long id){
        if(id < 0){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        Product product = productService.getProductById(id);
        if(product == null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        ProductPitchDto productPitchDto = new ProductPitchDto();
        productPitchDto.setId(product.getId());
        productPitchDto.setPitch(pitchService.generatePitch(product));
        return new ResponseEntity<>(productPitchDto,HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto){
        if(productDto == null){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Product product = productService.createProduct(productDto);
        return new ResponseEntity<>(from(product),HttpStatus.CREATED);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void>  deleteProduct(@PathVariable Long id){

         boolean isDeleted = productService.deleteProductById(id);
         if(isDeleted) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
         return new ResponseEntity<>(HttpStatus.NOT_FOUND);

        }

        @GetMapping("/search")
    public PagedModel<ProductDto> getProductsInPriceRange(
                                   @RequestParam(required = false) BigDecimal minPrice,
                                   @RequestParam(required = false) BigDecimal maxPrice,
                                   Pageable pageable){

            Page<ProductDto> products = productService
                    .getProductsInPriceRange(minPrice,maxPrice,pageable)
                    .map(x -> from(x));
            return new PagedModel<>(products);
    }

    }



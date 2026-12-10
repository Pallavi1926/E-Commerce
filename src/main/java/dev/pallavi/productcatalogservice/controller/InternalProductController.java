package dev.pallavi.productcatalogservice.controller;

import dev.pallavi.productcatalogservice.service.ProductImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/products")
public class InternalProductController {

    private final ProductImportService productImportService;

    public InternalProductController(
            ProductImportService ProductImportService){
        this.productImportService = ProductImportService;
    }

    @PostMapping("/import")
    public ResponseEntity<String> importProduct(){
        int count = productImportService.importProducts();
        return ResponseEntity.ok("Imported "+count+" products");
    }
}

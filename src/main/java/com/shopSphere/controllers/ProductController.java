package com.shopSphere.controllers;

import com.shopSphere.entities.Product;
import com.shopSphere.services.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService service;

    @PostMapping
    public ResponseEntity<Product> saveProduct(@RequestBody Product product) {
        log.info("API Called :POST /products");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveProduct(product));
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        log.info("API Called :GET /products");
        return ResponseEntity.status(HttpStatus.OK).body(service.getAllProducts());
    }
    /*for above method we can use pagingation if list is huge
    @GetMapping
    public Page<ProductDTO> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getAllProducts(page, size);
    }
    * */

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductByID(@PathVariable Integer id) {
        log.info("API Called :GET /products/{}", id);
        return ResponseEntity.status(HttpStatus.FOUND).body(service.getProductByID(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProductById(@PathVariable Integer id, @RequestBody Product product) {
        log.info("API Called :PUT /products/{}",id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.updateProductById(id, product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProductByID(@PathVariable Integer id) {
        log.info("API Called :DELETE /products/{}",id);
        return ResponseEntity.status(HttpStatus.OK).body(service.deleteProductByID(id));
    }
}

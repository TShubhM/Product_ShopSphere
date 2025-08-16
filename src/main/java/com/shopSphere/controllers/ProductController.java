package com.shopSphere.controllers;

import com.shopSphere.entities.Product;
import com.shopSphere.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService service;

    @PostMapping
    public ResponseEntity<Product> saveProduct(@RequestBody Product product){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveProduct(product));
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(){
        return ResponseEntity.status(HttpStatus.OK).body(service.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductByID(@PathVariable Integer id){
        return ResponseEntity.status(HttpStatus.FOUND).body(service.getProductByID(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProductById(@PathVariable Integer id, @RequestBody Product product){
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.updateProductById(id,product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProductByID(@PathVariable Integer id){
        return ResponseEntity.status(HttpStatus.OK).body(service.deleteProductByID(id));
    }
}

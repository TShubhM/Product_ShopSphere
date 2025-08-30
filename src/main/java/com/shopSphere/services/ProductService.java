package com.shopSphere.services;

import com.shopSphere.entities.Product;
import com.shopSphere.exceptions.ProductNotFoundException;
import com.shopSphere.exceptions.ProductSaveException;
import com.shopSphere.repository.ProductRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepo repo;


    public Product saveProduct(Product product) {
        if (product == null) {
            log.warn("Attempted to save a null product");
            throw new IllegalArgumentException("Product cannot be null");
        }
        try {
            Product savedProduct = repo.save(product);
            log.info("Product saved successfully with ID {}", savedProduct.getId());
            return savedProduct;
        } catch (Exception ex) {
            log.error("Error saving Product {}", product, ex);
            throw new ProductSaveException("Failed to save product ", ex);
        }
    }

    public List<Product> getAllProducts() {
        List<Product> products = repo.findAll();
        if (products.isEmpty()) {
            log.warn("No product found in database");
            return Collections.emptyList();
        }
        log.info("Fetched {} Products", products.size());
        return products;
        /*products = cache name (region/namespace)
        Keys = method parameters (page, size)
        Values = method return value (Page<ProductDTO>)*/

//        Code to implement for caching (db changed to company)
        /*@Cacheable(value = "products") // cache by default (page & size act as cache keys)
    public Page<ProductDTO> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<ProductDTO> productPage = repo.findAll(pageable)
                .map(p -> new ProductDTO(p.getId(), p.getName(), p.getPrice()));

        if (productPage.isEmpty()) {
            log.warn("No products found (page={}, size={})", page, size);
        } else {
            log.info("Fetched {} products (page={}, size={})",
                      productPage.getContent().size(), page, size);
        }

        return productPage;
    }*/
    }

    @Cacheable(value = "products", key = "#id")
    public Product getProductByID(Integer id) {
        if (id == null || id <= 0) {
            log.warn("Invalid product id requested: {}", id);
            throw new IllegalArgumentException("Product id must be positive and not null");
        }

        log.info("Fetching product with id {}", id);

        return repo.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with id {}", id);
                    return new ProductNotFoundException("Product not found with id: " + id);
                });
    }


    @CachePut(value = "products", key = "#id")
    public Product updateProductById(Integer id, Product product) {
        if (id == null || id <= 0) {
            log.warn("Invalid product id for update: {}", id);
            throw new IllegalArgumentException("Product id must be positive and not null");
        }
        if (product == null) {
            log.warn("Attempted to update product with null data for id {}", id);
            throw new IllegalArgumentException("Product data cannot be null");
        }

        Product existingProduct = repo.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        // ✅ Update only non-null (and valid) fields
        if (product.getName() != null && !product.getName().isBlank()) {
            existingProduct.setName(product.getName());
        }
        if (product.getPrice() > 0) {
            existingProduct.setPrice(product.getPrice());
        }
        if (product.getBrand() != null && !product.getBrand().isBlank()) {
            existingProduct.setBrand(product.getBrand());
        }
        if (product.getCategory() != null && !product.getCategory().isBlank()) {
            existingProduct.setCategory(product.getCategory());
        }
        if (product.getSubCategory() != null) {
            existingProduct.setSubCategory(product.getSubCategory());
        }
        if (product.getDescription() != null) {
            existingProduct.setDescription(product.getDescription());
        }

        Product updatedProduct = repo.save(existingProduct);
        log.info("Product updated successfully with id {}", updatedProduct.getId());

        return updatedProduct;
    }


    @CacheEvict(value = "products", key = "#id")
    public String deleteProductByID(Integer id) {
        if (id == null || id <= 0) {
            log.warn("Invalid product id requested for deletion: {}", id);
            throw new IllegalArgumentException("Product id must be positive and not null");
        }

        if (!repo.existsById(id)) {
            log.error("Product not found for deletion, id {}", id);
            throw new ProductNotFoundException("Product with ID " + id + " not found.");
        }

        repo.deleteById(id);
        log.info("Product with ID {} has been deleted successfully", id);

        return "Product with ID " + id + " has been deleted successfully.";
    }


}

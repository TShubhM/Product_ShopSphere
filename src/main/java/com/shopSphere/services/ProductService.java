package com.shopSphere.services;

import com.shopSphere.entities.Product;
import com.shopSphere.exceptions.ProductNotFoundException;
import com.shopSphere.exceptions.ProductSaveException;
import com.shopSphere.repository.ProductRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

//        Code to implement caching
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

    //    Create custom exception for Product Not Found
    public Product getProductByID(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ProductNotFoundException("Product not Found"));
    }

    public Product updateProductById(Integer id, Product product) {
        Product ExistingProduct = repo.findById(id).orElseThrow(() -> new ProductNotFoundException("Product not Found"));
        ExistingProduct.setPrice(product.getPrice());
        ExistingProduct.setName(product.getName());
        return repo.save(ExistingProduct);
    }

    public String deleteProductByID(Integer id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return "Product with ID " + id + " has been deleted successfully.";
        } else throw new ProductNotFoundException("Product with ID " + id + " Not found.");
    }


}

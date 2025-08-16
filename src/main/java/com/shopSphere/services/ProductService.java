package com.shopSphere.services;

import com.shopSphere.entities.Product;
import com.shopSphere.exceptions.ProductNotFoundException;
import com.shopSphere.repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepo repo;


    public Product saveProduct(Product product) {
        return repo.save(product);
    }

    public List<Product> getAllProducts() {
        return repo.findAll();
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

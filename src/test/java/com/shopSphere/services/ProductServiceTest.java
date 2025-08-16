package com.shopSphere.services;

import com.shopSphere.entities.Product;
import com.shopSphere.repository.ProductRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private ProductRepo repo;

    @InjectMocks
    private ProductService service;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = new Product();
        sampleProduct.setId(1);
        sampleProduct.setName("Realme 7");
        sampleProduct.setPrice(15000);
        sampleProduct.setBrand("Realme");
        sampleProduct.setCategory("Electronics");
    }

    @Test
    public void saveProductTest() {
        when(repo.save(any(Product.class))).thenReturn(sampleProduct);
        Product saved = service.saveProduct(sampleProduct);

        assertNotNull(saved);
        assertEquals("Realme 7", saved.getName());
        verify(repo, times(1)).save(sampleProduct);
//        "Verify that the save method was called once on the repo mock, and it was called with the exact object sampleProduct."
    }

    @Test
    public void getAllProductsTest() {
        when(repo.findAll()).thenReturn(Arrays.asList(sampleProduct));
        List<Product> allProducts = service.getAllProducts();
        assertNotNull(allProducts);
        assertEquals(1, allProducts.size());
        assertEquals("Realme 7", allProducts.get(0).getName());
        verify(repo, times(1)).findAll();
    }

    @Test
    public void getProductByIDWhenFoundTest() {
        when(repo.findById(1)).thenReturn(Optional.of(sampleProduct));
        Product productByID = service.getProductByID(1);

        assertNotNull(productByID);
        assertEquals(15000, productByID.getPrice());
        verify(repo, times(1)).findById(1);
    }

    @Test
    public void getProductByIDWhenNotFoundTest() {
        when(repo.findById(1)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getProductByID(1));
        assertEquals("Product not Found", ex.getMessage());
        verify(repo, times(1)).findById(1);
    }

    @Test
    public void updateProductByIDWhenFoundTest() {
        Product updateProduct = new Product();
        updateProduct.setName("Oppo v3");
        updateProduct.setPrice(13000);
        when(repo.findById(1)).thenReturn(Optional.of(sampleProduct));
        when(repo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product updatedProduct = service.updateProductById(1, updateProduct);

        assertEquals("Oppo v3", updatedProduct.getName());
        assertEquals(13000, updatedProduct.getPrice());
        verify(repo, times(1)).findById(1);
        verify(repo, times(1)).save(sampleProduct);
    }

    @Test
    public void updateProductByIDNotFoundTest() {
        when(repo.findById(1)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.updateProductById(1, sampleProduct));

        assertEquals("Product not Found", ex.getMessage());
        verify(repo, times(1)).findById(1);
        verify(repo, never()).save(any());
    }

    @Test
    public void deleteProductByIDTest() {
        doNothing().when(repo).deleteById(1);
    /*doNothing()
    It tells Mockito: "When this method is called, don’t actually do anything."
    This is needed for void methods because normal when(...).thenReturn(...) syntax doesn’t work for them (there’s nothing to return).*/
        String res = service.deleteProductByID(1);

        assertEquals("Product with ID 1 has been deleted successfully.", res);
        verify(repo, times(1)).deleteById(1);
    }
}

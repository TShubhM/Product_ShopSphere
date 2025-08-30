package com.shopSphere.services;

import com.shopSphere.entities.Product;
import com.shopSphere.exceptions.ProductNotFoundException;
import com.shopSphere.exceptions.ProductSaveException;
import com.shopSphere.repository.ProductRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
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
    void testSaveProduct_Success() {
        when(repo.save(sampleProduct)).thenReturn(sampleProduct);
        Product result = service.saveProduct(sampleProduct);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Realme 7", result.getName());
        verify(repo, times(1)).save(sampleProduct);
    }

    @Test
    void testSaveProduct_NullProduct_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.saveProduct(null));

        assertEquals("Product cannot be null", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void testSaveProduct_RepoThrowsException_ThrowsProductSaveException() {
        when(repo.save(sampleProduct)).thenThrow(new RuntimeException("DB failure"));

        ProductSaveException ex = assertThrows(ProductSaveException.class,
                () -> service.saveProduct(sampleProduct));
        System.out.println(ex.getMessage());
        assertTrue(ex.getMessage().contains("Failed to save product"));
        verify(repo, times(1)).save(sampleProduct);
    }

    @Test
    void testGetAllProducts_WhenProductsExist() {
        List<Product> products = Arrays.asList(sampleProduct);
        when(repo.findAll()).thenReturn(products);

        List<Product> result = service.getAllProducts();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Realme 7", result.get(0).getName());
        verify(repo, times(1)).findAll();
    }

    @Test
    void testGetAllProducts_WhenNoProductsExist() {
        when(repo.findAll()).thenReturn(Collections.emptyList());

        List<Product> result = service.getAllProducts();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repo, times(1)).findAll();
    }

    @Test
    void testGetProductByID_WhenIdIsNull_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getProductByID(null));

        assertEquals("Product id must be positive and not null", ex.getMessage());
        verify(repo, never()).findById(any());
    }

    @Test
    void testGetProductByID_WhenIdIsZeroOrNegative_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getProductByID(0));

        assertEquals("Product id must be positive and not null", ex.getMessage());
        verify(repo, never()).findById(any());
    }

    @Test
    void testGetProductByID_WhenProductExists() {
        when(repo.findById(1)).thenReturn(Optional.of(sampleProduct));

        Product result = service.getProductByID(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Realme 7", result.getName());
        verify(repo, times(1)).findById(1);
    }

    @Test
    void testGetProductByID_WhenProductNotFound_ThrowsException() {
        when(repo.findById(1)).thenReturn(Optional.empty());

        ProductNotFoundException ex = assertThrows(ProductNotFoundException.class,
                () -> service.getProductByID(1));

        assertEquals("Product not found with id: 1", ex.getMessage());
        verify(repo, times(1)).findById(1);
    }

    @Test
    public void getProductByIDWhenNotFoundTest() {
        when(repo.findById(1)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getProductByID(1));
        assertEquals("Product not found with id: 1", ex.getMessage());
        verify(repo, times(1)).findById(1);
    }

    @Test
    void testUpdateProductById_InvalidId_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.updateProductById(0, new Product()));

        assertEquals("Product id must be positive and not null", ex.getMessage());
        verify(repo, never()).findById(any());
    }

    @Test
    void testUpdateProductById_NullProduct_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.updateProductById(1, null));

        assertEquals("Product data cannot be null", ex.getMessage());
        verify(repo, never()).findById(any());
    }

    @Test
    void testUpdateProductById_ProductNotFound_ThrowsException() {
        when(repo.findById(1)).thenReturn(Optional.empty());

        ProductNotFoundException ex = assertThrows(ProductNotFoundException.class,
                () -> service.updateProductById(1, new Product()));

        assertEquals("Product not found with id: 1", ex.getMessage());
        verify(repo, times(1)).findById(1);
        verify(repo, never()).save(any());
    }

    @Test
    void testUpdateProductById_SuccessfulUpdate() {
        Product updateRequest = new Product();
        updateRequest.setName("New Name");
        updateRequest.setPrice(200.0);
        updateRequest.setBrand("New Brand");
        updateRequest.setCategory("New Category");
        updateRequest.setSubCategory("New Sub");
        updateRequest.setDescription("New Desc");

        when(repo.findById(1)).thenReturn(Optional.of(sampleProduct));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.updateProductById(1, updateRequest);

        assertEquals("New Name", result.getName());
        assertEquals(200.0, result.getPrice());
        assertEquals("New Brand", result.getBrand());
        assertEquals("New Category", result.getCategory());
        assertEquals("New Sub", result.getSubCategory());
        assertEquals("New Desc", result.getDescription());

        verify(repo, times(1)).findById(1);
        verify(repo, times(1)).save(sampleProduct);
    }

    @Test
    void testUpdateProductById_PartialUpdate_DoesNotOverwriteWithNullOrInvalidValues() {
        Product updateRequest = new Product();
        updateRequest.setPrice(300.0);

        when(repo.findById(1)).thenReturn(Optional.of(sampleProduct));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.updateProductById(1, updateRequest);

        assertEquals("Realme 7", result.getName());
        assertEquals(300.0, result.getPrice());
        assertEquals("Realme", result.getBrand());
        assertEquals("Electronics", result.getCategory());

        verify(repo, times(1)).findById(1);
        verify(repo, times(1)).save(sampleProduct);
    }

    @Test
    void deleteProductById_Success() {
        Integer sampleProductId = 1;
        when(repo.existsById(sampleProductId)).thenReturn(true);

        String result = service.deleteProductByID(sampleProductId);

        assertEquals("Product with ID 1 has been deleted successfully.", result);
        verify(repo, times(1)).deleteById(sampleProductId);
    }

    @Test
    void deleteProductById_InvalidId_ShouldThrowException() {
        Integer invalidId = 0;

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.deleteProductByID(invalidId)
        );

        assertEquals("Product id must be positive and not null", ex.getMessage());
        verify(repo, never()).deleteById(anyInt());
    }

    @Test
    void deleteProductById_NotFound_ShouldThrowException() {
        Integer sampleProductId = 100;
        when(repo.existsById(sampleProductId)).thenReturn(false);

        ProductNotFoundException ex = assertThrows(
                ProductNotFoundException.class,
                () -> service.deleteProductByID(sampleProductId)
        );

        assertEquals("Product with ID 100 not found.", ex.getMessage());
        verify(repo, never()).deleteById(anyInt());
    }
}

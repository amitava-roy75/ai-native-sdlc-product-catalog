import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateProduct() {
        Product product = new Product(1, "Test Product", "Category1", 100.0);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product savedProduct = productService.createProduct(product);

        assertNotNull(savedProduct);
        assertEquals(product.getId(), savedProduct.getId());
        assertEquals(product.getName(), savedProduct.getName());
        assertEquals(product.getCategory(), savedProduct.getCategory());
        assertEquals(product.getPrice(), savedProduct.getPrice());

        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testGetAllProducts() {
        Product product1 = new Product(1, "Product1", "Category1", 100.0);
        Product product2 = new Product(2, "Product2", "Category2", 200.0);
        List<Product> products = Arrays.asList(product1, product2);

        when(productRepository.findAll()).thenReturn(products);

        List<Product> retrievedProducts = productService.getAllProducts();

        assertNotNull(retrievedProducts);
        assertEquals(2, retrievedProducts.size());
        assertEquals(product1, retrievedProducts.get(0));
        assertEquals(product2, retrievedProducts.get(1));

        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testSearchByName() {
        Product product = new Product(1, "Test Product", "Category1", 100.0);
        List<Product> products = Arrays.asList(product);

        when(productRepository.findByName("Test Product")).thenReturn(products);

        List<Product> retrievedProducts = productService.searchByName("Test Product");

        assertNotNull(retrievedProducts);
        assertEquals(1, retrievedProducts.size());
        assertEquals(product, retrievedProducts.get(0));

        verify(productRepository, times(1)).findByName("Test Product");
    }

    @Test
    void testSearchByCategory() {
        Product product1 = new Product(1, "Product1", "Category1", 100.0);
        Product product2 = new Product(2, "Product2", "Category1", 200.0);
        List<Product> products = Arrays.asList(product1, product2);

        when(productRepository.findByCategory("Category1")).thenReturn(products);

        List<Product> retrievedProducts = productService.searchByCategory("Category1");

        assertNotNull(retrievedProducts);
        assertEquals(2, retrievedProducts.size());
        assertEquals(product1, retrievedProducts.get(0));
        assertEquals(product2, retrievedProducts.get(1));

        verify(productRepository, times(1)).findByCategory("Category1");
    }
}
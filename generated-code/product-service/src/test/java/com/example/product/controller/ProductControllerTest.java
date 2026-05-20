import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private JacksonTester<Product> jsonProduct;

    @BeforeEach
    public void setup() {
        JacksonTester.initFields(this, new ObjectMapper());
    }

    @Test
    public void testCreateProduct() throws Exception {
        Product newProduct = new Product(1L, "Test Product", "Test Category", 100.0);
        when(productService.createProduct(any(Product.class))).thenReturn(newProduct);

        mockMvc.perform(post("/products")
               .contentType(MediaType.APPLICATION_JSON)
               .content(jsonProduct.write(newProduct).getJson()))
               .andExpect(status().isCreated());
    }

    @Test
    public void testGetAllProducts() throws Exception {
        when(productService.getAllProducts()).thenReturn(java.util.List.of(new Product(1L, "Test Product", "Test Category", 100.0)));

        mockMvc.perform(get("/products")
                .contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk());
    }

    @Test
    public void testSearchProducts() throws Exception {
        when(productService.searchProducts("Test")).thenReturn(java.util.List.of(new Product(1L, "Test Product", "Test Category", 100.0)));

        mockMvc.perform(get("/products/search")
                .param("query", "Test")
               .contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk());
    }

    @Test
    public void testGetProductsByCategory() throws Exception {
        when(productService.getProductsByCategory("Test Category")).thenReturn(java.util.List.of(new Product(1L, "Test Product", "Test Category", 100.0)));

        mockMvc.perform(get("/products/category")
                .param("category", "Test Category")
               .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
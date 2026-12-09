package vn.iotstar;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@SpringBootTest
@AutoConfigureMockMvc
class GraphqlApiAndWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    private Category catLaptop;
    private Category catPhone;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();

        catLaptop = categoryRepository.save(new Category(null, "Laptop", null, new ArrayList<>()));
        catPhone = categoryRepository.save(new Category(null, "Phone", null, new ArrayList<>()));

        productRepository.save(new Product(null, "MacBook Pro", 5, "Apple M4", 45000000.0, null, catLaptop));
        productRepository.save(new Product(null, "ASUS Vivobook", 10, "Core i5", 15000000.0, null, catLaptop));
        productRepository.save(new Product(null, "Galaxy A35", 20, "Samsung 5G", 7500000.0, null, catPhone));
    }

    private String gqlPayload(String query, Map<String, Object> variables) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "query", query,
                "variables", variables == null ? Map.of() : variables));
    }

    @Test
    void productsOrderByPriceAsc_returnsSortedFromLowestToHighest() throws Exception {
        String query = "query { productsOrderByPriceAsc { id title price category { name } } }";

        MvcResult res = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(query, null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsOrderByPriceAsc", hasSize(3)))
                .andExpect(jsonPath("$.data.productsOrderByPriceAsc[0].title", is("Galaxy A35")))
                .andExpect(jsonPath("$.data.productsOrderByPriceAsc[1].title", is("ASUS Vivobook")))
                .andExpect(jsonPath("$.data.productsOrderByPriceAsc[2].title", is("MacBook Pro")))
                .andReturn();

        JsonNode arr = objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("productsOrderByPriceAsc");
        double p0 = arr.get(0).path("price").asDouble();
        double p1 = arr.get(1).path("price").asDouble();
        double p2 = arr.get(2).path("price").asDouble();
        assertTrue(p0 <= p1 && p1 <= p2);
    }

    @Test
    void productsByCategory_returnsOnlySelectedCategoryProducts() throws Exception {
        String query = "query($cid: ID!) { productsByCategory(categoryId: $cid) { id title price } }";

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(query, Map.of("cid", catLaptop.getId()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsByCategory", hasSize(2)))
                .andExpect(jsonPath("$.data.productsByCategory[0].title", is("ASUS Vivobook")))
                .andExpect(jsonPath("$.data.productsByCategory[1].title", is("MacBook Pro")));
    }

    @Test
    void categoryCrudAndPaginatedSearch_worksEndToEnd() throws Exception {
        // Create
        String createMut = "mutation($in: CategoryInput!) { createCategory(input: $in) { id name } }";
        MvcResult createRes = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(createMut, Map.of("in", Map.of("name", "Gaming Gear")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createCategory.name", is("Gaming Gear")))
                .andReturn();

        String newId = objectMapper.readTree(createRes.getResponse().getContentAsString())
                .path("data").path("createCategory").path("id").asText();

        // Paginated search
        String pageQuery = "query { categoriesPage(keyword: \"Gaming\", page: 0, size: 2) { totalElements content { name } } }";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(pageQuery, null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoriesPage.totalElements", is(1)));

        // Update
        String updateMut = "mutation($id: ID!, $in: CategoryInput!) { updateCategory(id: $id, input: $in) { id name } }";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(updateMut, Map.of("id", newId, "in", Map.of("name", "Pro Gaming Gear")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updateCategory.name", is("Pro Gaming Gear")));

        // Delete
        String delMut = "mutation($id: ID!) { deleteCategory(id: $id) }";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(delMut, Map.of("id", newId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleteCategory", is(true)));
    }

    @Test
    void productCrudAndPaginatedSearch_worksEndToEnd() throws Exception {
        String createMut = "mutation($in: ProductInput!) { createProduct(input: $in) { id title price category { name } } }";
        Map<String, Object> input = Map.of(
                "title", "iPhone 16",
                "quantity", 15,
                "description", "Flagship",
                "price", 22990000.0,
                "categoryId", catPhone.getId());

        MvcResult createRes = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(createMut, Map.of("in", input))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createProduct.title", is("iPhone 16")))
                .andExpect(jsonPath("$.data.createProduct.category.name", is("Phone")))
                .andReturn();

        String prodId = objectMapper.readTree(createRes.getResponse().getContentAsString())
                .path("data").path("createProduct").path("id").asText();

        // Paginated search
        String pageQuery = "query { productsPage(keyword: \"\", page: 0, size: 2) { totalElements totalPages content { title } } }";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(pageQuery, null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsPage.totalElements", is(4)))
                .andExpect(jsonPath("$.data.productsPage.totalPages", is(2)))
                .andExpect(jsonPath("$.data.productsPage.content", hasSize(2)));

        // Update
        String updateMut = "mutation($id: ID!, $in: ProductInput!) { updateProduct(id: $id, input: $in) { id title price } }";
        Map<String, Object> upInput = Map.of(
                "title", "iPhone 16 Plus",
                "quantity", 10,
                "description", "Updated",
                "price", 25990000.0,
                "categoryId", catPhone.getId());
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(updateMut, Map.of("id", prodId, "in", upInput))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updateProduct.title", is("iPhone 16 Plus")));

        // Delete
        String delMut = "mutation($id: ID!) { deleteProduct(id: $id) }";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gqlPayload(delMut, Map.of("id", prodId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleteProduct", is(true)));
    }

    @Test
    void thymeleafPages_renderSuccessfully() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tất cả sản phẩm (Giá từ thấp đến cao)")));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CRUD &amp; Tìm kiếm phân trang Category")));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CRUD &amp; Tìm kiếm phân trang Product")));
    }
}

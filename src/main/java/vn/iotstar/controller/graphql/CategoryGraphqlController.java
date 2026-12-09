package vn.iotstar.controller.graphql;

import java.util.List;
import java.util.Optional;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.CategoryPage;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.ProductService;

@Controller
public class CategoryGraphqlController {

    private final CategoryService categoryService;
    private final ProductService productService;

    public CategoryGraphqlController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @QueryMapping
    public List<Category> categories() {
        return categoryService.findAll();
    }

    @QueryMapping
    public Optional<Category> categoryById(@Argument Long id) {
        return categoryService.findById(id);
    }

    @QueryMapping
    public CategoryPage categoriesPage(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        return categoryService.searchPaginated(
                keyword,
                page == null ? 0 : page,
                size == null ? 5 : size);
    }

    @SchemaMapping(typeName = "Category", field = "products")
    public List<Product> products(Category category) {
        return productService.findByCategoryId(category.getId());
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        return categoryService.create(input);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        return categoryService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        return categoryService.delete(id);
    }
}

package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.ProductInput;
import vn.iotstar.dto.ProductPage;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> findAllOrderByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    @Transactional(readOnly = true)
    public List<Product> findByCategoryId(Long categoryId) {
        return productRepository.findByCategoryIdOrderByPriceAsc(categoryId);
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public ProductPage searchPaginated(String keyword, Long categoryId, int page, int size) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by("price").ascending());
        Page<Product> p;
        if (categoryId != null) {
            p = productRepository.findByCategoryIdAndTitleContainingIgnoreCase(categoryId, safeKeyword, pageable);
        } else {
            p = productRepository.findByTitleContainingIgnoreCase(safeKeyword, pageable);
        }
        return new ProductPage(
                p.getContent(),
                p.getNumber(),
                p.getSize(),
                (int) p.getTotalElements(),
                p.getTotalPages());
    }

    public Product create(ProductInput input) {
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category id = " + input.getCategoryId()));
        Product product = new Product();
        product.setTitle(input.getTitle());
        product.setQuantity(input.getQuantity());
        product.setDescription(input.getDescription());
        product.setPrice(input.getPrice());
        product.setImages(input.getImages());
        product.setCategory(category);
        return productRepository.save(product);
    }

    public Product update(Long id, ProductInput input) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Product id = " + id));
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category id = " + input.getCategoryId()));
        existing.setTitle(input.getTitle());
        existing.setQuantity(input.getQuantity());
        existing.setDescription(input.getDescription());
        existing.setPrice(input.getPrice());
        existing.setImages(input.getImages());
        existing.setCategory(category);
        return productRepository.save(existing);
    }

    public boolean delete(Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }
}

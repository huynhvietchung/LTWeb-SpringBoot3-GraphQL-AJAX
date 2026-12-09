package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.CategoryPage;
import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public CategoryPage searchPaginated(String keyword, int page, int size) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        Page<Category> p = categoryRepository.findByNameContainingIgnoreCase(
                safeKeyword, PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by("id").ascending()));
        return new CategoryPage(
                p.getContent(),
                p.getNumber(),
                p.getSize(),
                (int) p.getTotalElements(),
                p.getTotalPages());
    }

    public Category create(CategoryInput input) {
        Category category = new Category();
        category.setName(input.getName());
        category.setImages(input.getImages());
        return categoryRepository.save(category);
    }

    public Category update(Long id, CategoryInput input) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category với id = " + id));
        existing.setName(input.getName());
        if (input.getImages() != null) {
            existing.setImages(input.getImages());
        }
        return categoryRepository.save(existing);
    }

    public boolean delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }
}

package vn.iotstar.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iotstar.entity.Category;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryPage {
    private List<Category> content;
    private int page;
    private int size;
    private int totalElements;
    private int totalPages;
}

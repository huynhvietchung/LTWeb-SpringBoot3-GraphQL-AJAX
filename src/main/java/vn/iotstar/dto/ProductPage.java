package vn.iotstar.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iotstar.entity.Product;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductPage {
    private List<Product> content;
    private int page;
    private int size;
    private int totalElements;
    private int totalPages;
}

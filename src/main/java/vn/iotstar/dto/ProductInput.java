package vn.iotstar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductInput {
    private String title;
    private Integer quantity;
    private String description;
    private Double price;
    private String images;
    private Long categoryId;
}

package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebViewController {

    @GetMapping({"/", "/home"})
    public String homePage() {
        return "home";
    }

    @GetMapping("/categories")
    public String categoriesManagePage() {
        return "categories";
    }

    @GetMapping("/products")
    public String productsManagePage() {
        return "products";
    }
}

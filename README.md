# LTWeb - Spring Boot 3 GraphQL & Thymeleaf AJAX

**Thông tin sinh viên:**
- **Họ và tên:** Huỳnh Viết Chung
- **MSSV:** 24110009
- **Môn học:** Lập trình Web (WEBPR330479)

## Nội dung đã hoàn thành (Mục 5)
Viết API với **Spring for GraphQL** (`POST /graphql`) và render bằng **AJAX (jQuery)** hiển thị trên **Thymeleaf**:
1. **Trang chủ (`/`, `/home`):**
   - Hiển thị tất cả `Product` có `price` **từ thấp đến cao** (`productsOrderByPriceAsc`).
   - Lọc và hiển thị tất cả `Product` của **01 `Category`** được chọn (`productsByCategory(categoryId)`).
2. **Quản lý Category (`/categories`):**
   - CRUD đầy đủ (`createCategory`, `updateCategory`, `deleteCategory`) và tìm kiếm theo tên có phân trang (`categoriesPage`).
3. **Quản lý Product (`/products`):**
   - CRUD đầy đủ (`createProduct`, `updateProduct`, `deleteProduct`) và tìm kiếm theo tên / lọc theo Category có phân trang (`productsPage`).

## Chạy ứng dụng
```bash
./mvnw spring-boot:run
```
- Trang chủ (Home): `http://localhost:8083/home`
- Quản lý Product (CRUD + phân trang): `http://localhost:8083/products`
- Quản lý Category (CRUD + phân trang): `http://localhost:8083/categories`
- GraphiQL IDE: `http://localhost:8083/graphiql`
- H2 Console: `http://localhost:8083/h2-console`

# Sneaker Hub (Spring Boot) – Project Flow & Architecture Doc (Chi tiết toàn tập)

Tài liệu này giải thích **toàn bộ flow** của project một cách cặn kẽ nhất, giúp tất cả các thành viên trong nhóm hiểu được kiến trúc hệ thống, dòng chảy dữ liệu (data flow) từ lúc người dùng tương tác trên trình duyệt đến khi server xử lý và lưu vào cơ sở dữ liệu.

> **Stack Công Nghệ:** Java 17, Spring Boot 3.x, Thymeleaf, Spring Security, Spring Data JPA, MySQL.
> **Mô hình:** MVC (Model - View - Controller) kết hợp Service và Repository pattern.

---

## 1) Tổng Quan Kiến Trúc Mô Hình (Architecture)

Toàn bộ ứng dụng được chia thành các Layer (lớp) riêng biệt để đảm bảo tính module hóa, dễ bảo trì và dễ hiểu:

1. **Controller Layer (Lớp Điều Khiển):** Tiếp nhận các HTTP Request (GET, POST,...) từ người dùng. Lấy dữ liệu từ Request (param, form, file,...), gọi tầng Service để xử lý logic, sau đó chuẩn bị dữ liệu (Model) và trả về giao diện (View - Thymeleaf) phù hợp.
2. **Service Layer (Lớp Nghiệp Vụ):** Chứa toàn bộ "hồn cốt" logic của ứng dụng. Controller không tự tính toán hay trực tiếp gọi DB mà giao cho Service. Service sẽ kiểm tra điều kiện, tính toán tổng tiền, xử lý upload file, v.v...
3. **Repository Layer (Lớp Truy Xuất Dữ Liệu):** Sử dụng Spring Data JPA. Lớp này làm cầu nối giao tiếp với MySQL. Nó cung cấp sẵn các hàm như `findById`, `save`, `delete` hoặc các câu Query tùy chỉnh (`@Query`) để thao tác trên các bảng CSDL.
4. **Entity Layer (Lớp Thực Thể):** Các class Java (Plain Old Java Objects) ánh xạ (map) trực tiếp 1-1 với các bảng trong cơ sở dữ liệu MySQL (ví dụ: `Product`, `User`, `Order`, `Cart`).
5. **DTO Layer (Data Transfer Object):** Các class được dùng để chứa dữ liệu truyền qua lại giữa các lớp hoặc từ Client lên Server. Tại sao không dùng trực tiếp Entity? Vì Entity chứa toàn bộ dữ liệu bảng (kể cả những thứ nhạy cảm như Password), trong khi ta chỉ muốn hiển thị hoặc nhận một số trường nhất định (ví dụ Form đăng ký, Form cập nhật).
6. **View Layer (Thymeleaf + HTML/CSS/JS):** Giao diện hiển thị cho người dùng. Thymeleaf đóng vai trò là Template Engine, lấy dữ liệu từ Model do Controller cung cấp để render ra mã HTML cuối cùng trả về trình duyệt.

**Luồng đi của một Request điểu hình:**
`Browser` -> `Lớp Bảo Mật (Spring Security)` -> `Controller` -> `Service` -> `Repository` -> `MySQL` -> (Truy xuất xong trả ngược lại) -> `Controller` chuẩn bị data -> `Thymeleaf` render HTML -> `Browser` hiển thị.

---

## 2) Giải Thích Chi Tiết Các Thực Thể (Entities)

Các file trong thư mục `entity/` đóng vai trò mapping với Database:
- **User:** Lưu thông tin tài khoản (username, password, fullname, phone, role: ADMIN/CUSTOMER).
- **Category:** Danh mục giày (Nike, Adidas,...). Mỗi Product thuộc 1 Category.
- **Product:** Thông tin chung của một đôi giày (tên, giá cơ bản, mô tả, trạng thái ẩn/hiện).
- **Color & Size:** Các bảng danh mục màu sắc và kích cỡ.
- **ProductVariant:** Biến thể của sản phẩm. Một đôi giày (Product) có thể có nhiều biến thể (Kết hợp giữa Color và Size), mỗi biến thể có số lượng tồn kho (stock) riêng.
- **ProductImage:** Hình ảnh của sản phẩm. Một sản phẩm có thể có nhiều ảnh, hỗ trợ từ URL ngoài hoặc file upload từ máy tính. Có cờ đánh dấu ảnh chính (`isPrimary`).
- **Cart & CartItem:** Giỏ hàng của người dùng Customer. Lưu trữ các biến thể sản phẩm (Variant) mà họ đã chọn, kèm số lượng.
- **Order & OrderItem:** Đơn hàng và chi tiết đơn. Lưu lại lịch sử mua của khách (tổng tiền, trạng thái, ngày mua,...).

---

## 3) Giải Thích DTO (Data Transfer Objects)

- **SignupForm:** Chứa data khi người dùng vừa nhập Form đăng ký. Có các annotation `@NotBlank`, `@Size` để Spring tự động Validate (kiểm tra rỗng, độ dài hợp lệ) trước khi xử lý.
- **ProfileUpdateForm:** Chứa data để cập nhật thông tin cá nhân.
- **CartItemView:** DTO hiển thị giỏ hàng. Gom nhặt dữ liệu từ Product, Variant, CartItem để trả ra View một cách gọn gàng nhất (Tên giày, màu, size, giá, ảnh chính, số lượng).
- **ProductForm:** Sử dụng bên phía Admin để gom toàn bộ dữ liệu khi tạo mới hoặc sửa sản phẩm (thông tin cơ bản, danh sách variant, ảnh...). Tách biệt với Entity để Controller xử lý việc Validation và các logic bổ sung (ví dụ quick-add category) dễ dàng hơn.

---

## 4) Flow Chi Tiết Từng Phần

### 4.1 Quy Trình Xác Thực & Phân Quyền (Spring Security)

Security Config (`SecurityConfig.java`) đóng vai trò gác cổng:
- **Ai được phép vào đâu?** Các đường dẫn `/`, `/login`, `/signup`, `/css/**`, `/images/**`, `/uploads/**` là public. Đường dẫn `/customer/**` yêu cầu role `CUSTOMER`, `/admin/**` yêu cầu role `ADMIN`.
- **Flow Đăng nhập:**
  1. Người dùng vào `/login`, nhập `username` & `password`.
  2. Spring Security tự động can thiệp (chặn bắt Request POST `/login`). Nó gọi `CustomUserDetailsService` để vào CSDL tìm User bằng username.
  3. So sánh password (hiện tại demo plain text, `NoOpPasswordEncoder`).
  4. Nếu đúng chặn, gọi vào `RoleBasedAuthenticationSuccessHandler`. Tại đây, kiểm tra xem role là gì để Redirect: ADMIN về `/admin/home`, CUSTOMER về `/customer/home`.
- **Đăng ký:** Qua `SignupController` xử lý. Nhận `SignupForm`, kiểm tra trùng lặp username, tạo Entity `User` với role "CUSTOMER", lưu DB và cho phép redirect sang login.

### 4.2 Phần Khách Hàng (Customer Flow)

**Trang Chủ (Home) & Mua Sắm (Shop):**
- **Flow:** User vào `/customer/home`. `CustomerHomeController` lấy User hiện tại (lấy từ session Security), gọi Service để đếm số lượng giỏ hàng hiển thị trên Navbar. Lấy danh sách sản phẩm "Trending" (chỉ lấy các sản phẩm có `status = 'active'`) truyền vào model.
- **View:** Render `customer/home.html`. Dùng Thymeleaf `th:each` để lặp và in ra các thẻ Card sản phẩm.

**Trang Chi Tiết Sản Phẩm (Product Detail):**
- **Flow:** Click vào 1 đôi giày -> GET `/customer/product/{id}`. `CustomerProductController` tìm Product, liệt kê các `ProductImage` (ảnh chính và ảnh phụ), và lấy các `ProductVariant` nhóm theo Size và Màu Sắc truyền xuống Model.
- **Javascript sử dụng ở đây:** Ở trang này sử dụng JS mỏng để xử lý UX.
  - *Chuyển ảnh:* Khi click vào các ảnh thumb nhỏ bên dưới, đoạn JS nhỏ sẽ lấy URL của ảnh nhỏ gán đè lên ô ảnh to (Primary).
  - *Chọn biến thể (Màu & Size):* Do mỗi màu/size là một Variant_ID khác nhau, JS giúp bắt sự kiện click vào nút Size/Color để chốt lại Variant_ID cuối cùng trước khi bấm "Add to Cart".

**Giỏ Hàng & Thanh Toán (Cart & Checkout):**
- **Thêm vào giỏ (Add to Cart):** Form POST gửi `variantId` và `quantity` về `CartController`. `CartDbService` sẽ kiểm tra nếu Variant này đã có trong giỏ thì +dồn số lượng, chưa có thì tạo `CartItem` mới. (Dữ liệu giỏ hàng được MAP cứng vào DB theo tài khoản, nên đăng xuất đăng nhập không bị mất).
- **Trang Giỏ Hàng:**
  - Hiển thị danh sách item. Người dùng có thể tích chọn Checkbox các sản phẩm muốn mua.
  - **Javascript sử dụng:** Đoạn JS lặp qua các checkbox. Nếu User tick vào sản phẩm nào, giá sản phẩm đó sẽ được cộng dồn vào "Tổng Tiền (Total Pay)" góc dưới. Code JS giúp trải nghiệm realtime không cần Load lại trang khi chỉ vừa bấm chọn/bỏ chọn item. Nút "Checkout" chỉ sáng lên khi có ít nhất 1 item được chọn.
- **Thanh Toán (Checkout):**
  - POST mảng các `cartItemId` được tick sang `/customer/checkout`.
  - Service tính tổng tiền, tạo `Order`, lặp các `cartItemId` sinh ra các `OrderItem`, lưu tất cả xuống DB. Sau đó xóa các item đó khỏi Giỏ hàng.
  - Chuyển User tới trang Lịch sử đơn hàng (Orders).

### 4.3 Phần Quản Trị Viên (Admin Flow)

Admin có quyền truy cập vào các Controller có tiền tố `/admin/`. Các chức năng chính là CRUD (Thêm, Sửa, Xóa, Xem).

**Quản Lý Sản Phẩm (Product Management):**
- **Liệt Kê:** Controller gọi `ProductRepository.findAllActive()` (bỏ qua những cái đã xóa). Trả về Model hiển thị lên View dưới dạng lưới (Grid) hình ảnh.
- **Thêm Sửa (Save/Upload):**
  - Khi thêm mới hoặc Edit, dữ liệu được gom vào `ProductForm`.
  - **Upload Ảnh:** Nếu Admin chọn File upload, `ProductImageService` sẽ can thiệp. Lấy tệp đó, đổi lại tên tránh trùng lặp (dùng UUID), lưu vào thư mục cấu hình sẵn trên đĩa (vd: `uploads/`). Sau đó, lưu đường dẫn file đó xuống CSDL bảng `product_images`. Nhờ việc public thư mục upload trong cấu hình hệ thống, UI (Thymeleaf) có thể lôi ảnh ra hiển thị dựa trên đường dẫn ảo `/uploads/tên_file`.
  - **Quick Add Category:** Nếu lúc thêm giày mới Admin chưa thấy Brand phù hợp, họ điền thẳng tên mới vào một ô Input. Tuy Controller mong đợi `categoryId`, nhưng ta gài logic để nhận diện nếu gửi lên tên Text, Service lập tức tạo thực thể `Category` mới lưu xuống DB lấy ID, sau đó gán ID mới sinh đó cho Product.
  - **Sửa Sản Phẩm (Update):** Trang Edit được Controller đổ sẵn toàn bộ dữ liệu hiện tại của Giày (tên, mô tả, danh sách Variant hiện có, danh sách Ảnh). Điều này giúp Admin dễ dàng thấy và sửa lại thông số.
- **Xóa / Ẩn (Soft Delete):** Xóa sản phẩm không sử dụng lệnh `DELETE` thẳng trong DB vì nó dính tới Foreign Key trong các `Order` cũ. Ta cập nhật field trạng thái sang `deleted`. Ở các Query Select, ta dùng điều kiện lọc chỉ lấy `active`.

**Quản Lý Đơn Hàng & Danh Mục & User:**
- Tương tự như Product, Admin có các trang dạng Table để liệt kê Category, xem Order và User. Việc Update thông tin (sửa mật khẩu admin) dùng chung luồng với ProfileUpdateForm, thay password an toàn qua lớp UserService.

---

## 5) Tổng Kết Về Frontend & Javascript

- **Hạn Chế Lệ Thuộc JS:** Chức năng cốt lõi (Add cart, Update Info, Delete...) hoàn toàn có thể chạy không cần JS. Chúng ta dùng cơ chế gửi Thẻ `<form>` kinh điển của HTML kết hợp `th:action` và POST để phía Server tự bắt Request và Reload Redirect.
- **Nơi Bắt Buộc/Rất Cần JS:**
  - Trang đổi ảnh Preview, chọn Size/Color (Do liên quan tới Variant_ID ẩn bên dưới).
  - Checkbox tính tổng tiền trong Giỏ hàng (Để cập nhật số tiền động ngay tức khắc thay vì bấm nút "Tính Lại" và load lại server mệt mỏi).
- **CSS:** Toàn bộ Dark Mode tự tùy biến trong `styles.css` không dùng thư viện ngoài khổng lồ (bám sát Vibe Streetwear, background #0a1110, highlight Lime Green).

Đó là toàn bộ luồng lưu thông máu (data) cũng như bộ khung phân tách nhiệm vụ rõ ràng trong ứng dụng Sneaker Hub.

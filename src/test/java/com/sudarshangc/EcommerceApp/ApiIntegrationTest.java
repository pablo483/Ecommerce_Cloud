package com.sudarshangc.EcommerceApp;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sudarshangc.EcommerceApp.DTO.AuthRequest;
import com.sudarshangc.EcommerceApp.DTO.CategoryRequest;
import com.sudarshangc.EcommerceApp.DTO.ProductRequest;
import com.sudarshangc.EcommerceApp.DTO.ProductUpdateRequest;
import com.sudarshangc.EcommerceApp.DTO.SignUpRequest;
import com.sudarshangc.EcommerceApp.Entity.Category;
import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Entity.User;
import com.sudarshangc.EcommerceApp.Enum.ProductStatus;
import com.sudarshangc.EcommerceApp.Enum.Role;
import com.sudarshangc.EcommerceApp.Repository.CategoryRepository;
import com.sudarshangc.EcommerceApp.Repository.ProductRepository;
import com.sudarshangc.EcommerceApp.Repository.UserRepository;
import com.sudarshangc.EcommerceApp.Scheduled.LowStockScheduler;
import com.sudarshangc.EcommerceApp.Utils.JwtUtils;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private LowStockScheduler lowStockScheduler;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @MockitoBean
    private RedisTemplate<String, Object> redisTemplate;

    @MockitoBean
    private Cloudinary cloudinary;

    @MockitoBean
    private JavaMailSender javaMailSender;

    private User adminUser;
    private User vendorUser;
    private User otherVendorUser;
    private User customerUser;

    private String adminToken;
    private String vendorToken;
    private String otherVendorToken;
    private String customerToken;

    @SuppressWarnings("unchecked")
    private ValueOperations<String, Object> valueOperations;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() throws Exception {
        adminUser = User.builder()
                .id(new ObjectId())
                .userName("admin1")
                .email("admin1@test.com")
                .password(passwordEncoder.encode("adminPass"))
                .role(List.of(Role.ADMIN))
                .build();

        vendorUser = User.builder()
                .id(new ObjectId())
                .userName("vendor1")
                .email("vendor1@test.com")
                .password(passwordEncoder.encode("vendorPass"))
                .role(List.of(Role.VENDOR))
                .build();

        otherVendorUser = User.builder()
                .id(new ObjectId())
                .userName("vendor2")
                .email("vendor2@test.com")
                .password(passwordEncoder.encode("vendorPass2"))
                .role(List.of(Role.VENDOR))
                .build();

        customerUser = User.builder()
                .id(new ObjectId())
                .userName("customer1")
                .email("customer1@test.com")
                .password(passwordEncoder.encode("customerPass"))
                .role(List.of(Role.CUSTOMER))
                .build();

        when(userRepository.findByUserName("admin1")).thenReturn(adminUser);
        when(userRepository.findByUserName("vendor1")).thenReturn(vendorUser);
        when(userRepository.findByUserName("vendor2")).thenReturn(otherVendorUser);
        when(userRepository.findByUserName("customer1")).thenReturn(customerUser);

        adminToken = jwtUtils.generateToken("admin1");
        vendorToken = jwtUtils.generateToken("vendor1");
        otherVendorToken = jwtUtils.generateToken("vendor2");
        customerToken = jwtUtils.generateToken("customer1");

        valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        Uploader uploader = mock(Uploader.class);
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of("secure_url", "https://res.cloudinary.com/test/image/upload/sample.jpg"));
    }

    // =========================================================================
    // 1. AuthController (/public)
    // =========================================================================
    @Nested
    @DisplayName("AuthController (/public)")
    class AuthControllerTests {

        @Test
        @DisplayName("POST /public/signup - registers customer (201)")
        void signupCustomer_success() throws Exception {
            SignUpRequest req = new SignUpRequest();
            req.setUserName("newCustomer");
            req.setEmail("newCustomer@test.com");
            req.setPassword("secret123");

            when(userRepository.existsByUserName("newCustomer")).thenReturn(false);
            when(userRepository.existsByEmail("newCustomer@test.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            mockMvc.perform(post("/public/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(content().string("User registered successfully"));

            verify(userRepository).save(argThat(u ->
                    "newCustomer".equals(u.getUserName()) &&
                    u.getRole().contains(Role.CUSTOMER)));
        }

        @Test
        @DisplayName("POST /public/vendor - registers vendor (201)")
        void signupVendor_success() throws Exception {
            SignUpRequest req = new SignUpRequest();
            req.setUserName("newVendor");
            req.setEmail("newVendor@test.com");
            req.setPassword("secret123");

            when(userRepository.existsByUserName("newVendor")).thenReturn(false);
            when(userRepository.existsByEmail("newVendor@test.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            mockMvc.perform(post("/public/vendor")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(content().string(containsString("Vendor")));

            verify(userRepository).save(argThat(u -> u.getRole().contains(Role.VENDOR)));
        }

        @Test
        @DisplayName("POST /public/admin - ADMIN registers new admin (201)")
        void signupAdmin_asAdmin_success() throws Exception {
            SignUpRequest req = new SignUpRequest();
            req.setUserName("newAdmin");
            req.setEmail("newAdmin@test.com");
            req.setPassword("secret123");

            when(userRepository.existsByUserName("newAdmin")).thenReturn(false);
            when(userRepository.existsByEmail("newAdmin@test.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            mockMvc.perform(post("/public/admin")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(content().string(containsString("Admin")));

            verify(userRepository).save(argThat(u -> u.getRole().contains(Role.ADMIN)));
        }

        @Test
        @DisplayName("POST /public/admin - unauthenticated or non-admin is forbidden (403)")
        void signupAdmin_unauthenticated_forbidden() throws Exception {
            SignUpRequest req = new SignUpRequest();
            req.setUserName("hackerAdmin");
            req.setEmail("hacker@test.com");
            req.setPassword("secret123");

            mockMvc.perform(post("/public/admin")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /public/signup - duplicate username returns 409 Conflict")
        void signupCustomer_duplicateUsername_conflict() throws Exception {
            SignUpRequest req = new SignUpRequest();
            req.setUserName("customer1");
            req.setEmail("other@test.com");
            req.setPassword("secret123");

            when(userRepository.existsByUserName("customer1")).thenReturn(true);

            mockMvc.perform(post("/public/signup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409));
        }

        @Test
        @DisplayName("POST /public/login - invalid credentials returns 401 Unauthorized")
        void login_invalidCredentials_unauthorized() throws Exception {
            AuthRequest req = new AuthRequest();
            req.setUserName("customer1");
            req.setPassword("wrongPassword");

            mockMvc.perform(post("/public/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401));
        }

        @Test
        @DisplayName("POST /public/login - returns valid JWT token (200)")
        void login_success() throws Exception {
            AuthRequest req = new AuthRequest();
            req.setUserName("customer1");
            req.setPassword("customerPass");

            mockMvc.perform(post("/public/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token", not(emptyOrNullString())));
        }

        @Test
        @DisplayName("GET /public - ADMIN lists all users (200)")
        void getAllUsers_asAdmin_success() throws Exception {
            when(userRepository.findAll()).thenReturn(List.of(adminUser, vendorUser, customerUser));

            mockMvc.perform(get("/public")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[0].userName").value("admin1"));
        }

        @Test
        @DisplayName("GET /public - CUSTOMER is forbidden (403)")
        void getAllUsers_asCustomer_forbidden() throws Exception {
            mockMvc.perform(get("/public")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("GET /public/{username} - ADMIN gets user without leaking password (200)")
        void getUserByUserName_asAdmin_success() throws Exception {
            mockMvc.perform(get("/public/vendor1")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.userName").value("vendor1"))
                    .andExpect(jsonPath("$.email").value("vendor1@test.com"))
                    .andExpect(jsonPath("$.password").doesNotExist());
        }

        @Test
        @DisplayName("GET /public/{username} - VENDOR is forbidden (403)")
        void getUserByUserName_asVendor_forbidden() throws Exception {
            mockMvc.perform(get("/public/vendor1")
                            .header("Authorization", "Bearer " + vendorToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("PUT /public - updating only email preserves existing password hash (no double-encoding)")
        void updateUser_emailOnly_preservesPassword() throws Exception {
            SignUpRequest req = new SignUpRequest();
            req.setEmail("only-email@test.com");

            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            mockMvc.perform(put("/public")
                            .header("Authorization", "Bearer " + customerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value("only-email@test.com"))
                    .andExpect(jsonPath("$.password").doesNotExist());

            assertTrue(passwordEncoder.matches("customerPass", customerUser.getPassword()),
                    "Password should NOT be double-encoded when omitted from update request");
        }

        @Test
        @DisplayName("PUT /public - unauthenticated request is forbidden (403, not 500 NPE)")
        void updateUser_unauthenticated_forbidden() throws Exception {
            SignUpRequest req = new SignUpRequest();
            req.setEmail("anon@test.com");

            mockMvc.perform(put("/public")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Malformed or short Bearer header is rejected cleanly (403, not 500)")
        void jwtFilter_malformedToken_handledCleanly() throws Exception {
            mockMvc.perform(get("/redis/popular")
                            .header("Authorization", "Bearer"))
                    .andExpect(status().isForbidden());

            mockMvc.perform(get("/redis/popular")
                            .header("Authorization", "Bearer not-a-valid-jwt"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("DELETE /public/{username} - ADMIN deletes user (200)")
        void deleteUser_asAdmin_success() throws Exception {
            mockMvc.perform(delete("/public/customer1")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());

            verify(userRepository).delete(customerUser);
        }

        @Test
        @DisplayName("DELETE /public/{username} - CUSTOMER is forbidden (403)")
        void deleteUser_asCustomer_forbidden() throws Exception {
            mockMvc.perform(delete("/public/vendor1")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }
    }

    // =========================================================================
    // 2. CategoryController (/category)
    // =========================================================================
    @Nested
    @DisplayName("CategoryController (/category)")
    class CategoryControllerTests {

        @Test
        @DisplayName("POST /category - ADMIN creates category (200)")
        void createCategory_asAdmin_success() throws Exception {
            CategoryRequest req = new CategoryRequest();
            req.setName("Electronics");
            req.setDescription("Gadgets and devices");

            when(categoryRepository.existsByName("Electronics")).thenReturn(false);
            when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> {
                Category c = inv.getArgument(0);
                c.setId(new ObjectId());
                return c;
            });

            mockMvc.perform(post("/category")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Electronics"))
                    .andExpect(jsonPath("$.description").value("Gadgets and devices"));
        }

        @Test
        @DisplayName("POST /category - VENDOR is forbidden (403)")
        void createCategory_asVendor_forbidden() throws Exception {
            CategoryRequest req = new CategoryRequest();
            req.setName("Books");
            req.setDescription("All books");

            mockMvc.perform(post("/category")
                            .header("Authorization", "Bearer " + vendorToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("GET /category - ADMIN lists all categories (200)")
        void getAllCategories_asAdmin_success() throws Exception {
            Category cat = Category.builder()
                    .id(new ObjectId())
                    .name("Electronics")
                    .description("Devices")
                    .createdAt(LocalDateTime.now())
                    .build();
            when(categoryRepository.findAll()).thenReturn(List.of(cat));

            mockMvc.perform(get("/category")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].name").value("Electronics"));
        }

        @Test
        @DisplayName("GET /category - CUSTOMER is forbidden (403)")
        void getAllCategories_asCustomer_forbidden() throws Exception {
            mockMvc.perform(get("/category")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("DELETE /category/{category} - ADMIN deletes category (200)")
        void deleteCategory_asAdmin_success() throws Exception {
            mockMvc.perform(delete("/category/cat-123")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());

            verify(categoryRepository).deleteById("cat-123");
        }

        @Test
        @DisplayName("DELETE /category/{category} - unauthenticated is forbidden (403)")
        void deleteCategory_unauthenticated_forbidden() throws Exception {
            mockMvc.perform(delete("/category/cat-123"))
                    .andExpect(status().isForbidden());
        }
    }

    // =========================================================================
    // 3. ProductController (/vendor/product)
    // =========================================================================
    @Nested
    @DisplayName("ProductController (/vendor/product)")
    class ProductControllerTests {

        private Product sampleProduct;

        @BeforeEach
        void initProduct() {
            sampleProduct = Product.builder()
                    .id("prod-1")
                    .name("Wireless Mouse")
                    .description("Ergonomic optical mouse")
                    .price(29.99)
                    .stock(50)
                    .categoryId("cat-elec")
                    .vendorId("vendor1")
                    .status(ProductStatus.APPROVED)
                    .viewCount(5)
                    .imageUrls(List.of("https://res.cloudinary.com/test/image/upload/sample.jpg"))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
        }

        @Test
        @DisplayName("POST /vendor/product - VENDOR creates product with multipart data + images (201)")
        void createProduct_asVendor_success() throws Exception {
            ProductRequest req = new ProductRequest();
            req.setName("Mechanical Keyboard");
            req.setDescription("RGB tactile keyboard");
            req.setPrice(89.99);
            req.setStock(20);
            req.setCategoryId("cat-elec");

            MockMultipartFile dataPart = new MockMultipartFile(
                    "data", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(req));
            MockMultipartFile imagePart = new MockMultipartFile(
                    "images", "kb.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image-bytes".getBytes());

            when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
                Product p = inv.getArgument(0);
                p.setId("prod-new");
                return p;
            });

            mockMvc.perform(multipart("/vendor/product")
                            .file(dataPart)
                            .file(imagePart)
                            .header("Authorization", "Bearer " + vendorToken))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value("prod-new"))
                    .andExpect(jsonPath("$.name").value("Mechanical Keyboard"))
                    .andExpect(jsonPath("$.vendorId").value("vendor1"))
                    .andExpect(jsonPath("$.status").value("PENDING"))
                    .andExpect(jsonPath("$.imageUrls[0]").value("https://res.cloudinary.com/test/image/upload/sample.jpg"));
        }

        @Test
        @DisplayName("POST /vendor/product - CUSTOMER is forbidden (403)")
        void createProduct_asCustomer_forbidden() throws Exception {
            ProductRequest req = new ProductRequest();
            req.setName("Item");
            MockMultipartFile dataPart = new MockMultipartFile(
                    "data", "", MediaType.APPLICATION_JSON_VALUE, objectMapper.writeValueAsBytes(req));
            MockMultipartFile imagePart = new MockMultipartFile(
                    "images", "a.jpg", MediaType.IMAGE_JPEG_VALUE, "bytes".getBytes());

            mockMvc.perform(multipart("/vendor/product")
                            .file(dataPart)
                            .file(imagePart)
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /vendor/product/{productId} - VENDOR updates own product (200)")
        void updateProduct_asOwnerVendor_success() throws Exception {
            ProductUpdateRequest req = new ProductUpdateRequest();
            req.setName("Wireless Mouse Pro");
            req.setPrice(39.99);
            req.setStock(30);

            when(productRepository.findById("prod-1")).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

            mockMvc.perform(post("/vendor/product/prod-1")
                            .header("Authorization", "Bearer " + vendorToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Wireless Mouse Pro"))
                    .andExpect(jsonPath("$.price").value(39.99))
                    .andExpect(jsonPath("$.stock").value(30));
        }

        @Test
        @DisplayName("DELETE /vendor/product/{productId} - VENDOR deletes own product (204)")
        void deleteProduct_asOwnerVendor_success() throws Exception {
            when(productRepository.findById("prod-1")).thenReturn(Optional.of(sampleProduct));

            mockMvc.perform(delete("/vendor/product/prod-1")
                            .header("Authorization", "Bearer " + vendorToken))
                    .andExpect(status().isNoContent());

            verify(productRepository).delete(sampleProduct);
        }

        @Test
        @DisplayName("DELETE /vendor/product/{productId} - CUSTOMER is forbidden (403)")
        void deleteProduct_asCustomer_forbidden() throws Exception {
            mockMvc.perform(delete("/vendor/product/prod-1")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("GET /vendor/product/details/{productId} - authenticated user gets details & increments viewCount (200)")
        void getProductDetails_authenticated_success() throws Exception {
            when(productRepository.findById("prod-1")).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

            mockMvc.perform(get("/vendor/product/details/prod-1")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("prod-1"))
                    .andExpect(jsonPath("$.viewCount").value(6));
        }

        @Test
        @DisplayName("GET /vendor/product/details/{productId} - unauthenticated is forbidden (403)")
        void getProductDetails_unauthenticated_forbidden() throws Exception {
            mockMvc.perform(get("/vendor/product/details/prod-1"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("GET /vendor/product - lists approved products with price & stock filters (200)")
        void listProducts_withFilters_success() throws Exception {
            Product outOfStockProduct = Product.builder()
                    .id("prod-2")
                    .name("Expensive Out-of-Stock Item")
                    .price(500.0)
                    .stock(0)
                    .categoryId("cat-elec")
                    .status(ProductStatus.APPROVED)
                    .build();

            Page<Product> mockPage = new PageImpl<>(List.of(sampleProduct, outOfStockProduct));
            when(productRepository.findByCategoryIdAndStatus(eq("cat-elec"), eq(ProductStatus.APPROVED), any(Pageable.class)))
                    .thenReturn(mockPage);

            mockMvc.perform(get("/vendor/product")
                            .param("category", "cat-elec")
                            .param("minPrice", "10")
                            .param("maxPrice", "100")
                            .param("inStock", "true")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.content[0].id").value("prod-1"));
        }

        @Test
        @DisplayName("POST /vendor/product/{productId} - another VENDOR gets 403 Forbidden")
        void updateProduct_asDifferentVendor_forbidden() throws Exception {
            ProductUpdateRequest req = new ProductUpdateRequest();
            req.setName("Hijacked Product");

            when(productRepository.findById("prod-1")).thenReturn(Optional.of(sampleProduct));

            mockMvc.perform(post("/vendor/product/prod-1")
                            .header("Authorization", "Bearer " + otherVendorToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403));
        }

        @Test
        @DisplayName("GET /vendor/product/details/{productId} - missing product returns 404 Not Found")
        void getProductDetails_notFound() throws Exception {
            when(productRepository.findById("missing-id")).thenReturn(Optional.empty());

            mockMvc.perform(get("/vendor/product/details/missing-id")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));
        }

        @Test
        @DisplayName("GET /vendor/product/search - searches products by keyword (200)")
        void searchProducts_success() throws Exception {
            Page<Product> mockPage = new PageImpl<>(List.of(sampleProduct));
            when(productRepository.search(eq("Mouse"), any(Pageable.class))).thenReturn(mockPage);

            mockMvc.perform(get("/vendor/product/search")
                            .param("keyWord", "Mouse")
                            .param("page", "0")
                            .param("size", "10")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].name").value("Wireless Mouse"));
        }

        @Test
        @DisplayName("GET /vendor/product/product - VENDOR gets own products paginated (200)")
        void getProductsByVendor_asVendor_success() throws Exception {
            Page<Product> mockPage = new PageImpl<>(List.of(sampleProduct));
            when(productRepository.findByVendorId(eq("vendor1"), any(Pageable.class))).thenReturn(mockPage);

            mockMvc.perform(get("/vendor/product/product")
                            .header("Authorization", "Bearer " + vendorToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].vendorId").value("vendor1"));
        }

        @Test
        @DisplayName("GET /vendor/product/product - CUSTOMER is forbidden (403)")
        void getProductsByVendor_asCustomer_forbidden() throws Exception {
            mockMvc.perform(get("/vendor/product/product")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }
    }

    // =========================================================================
    // 4. AdminController (/admin)
    // =========================================================================
    @Nested
    @DisplayName("AdminController (/admin)")
    class AdminControllerTests {

        private Product pendingProduct;

        @BeforeEach
        void initPendingProduct() {
            pendingProduct = Product.builder()
                    .id("prod-pending-1")
                    .name("Pending Smart Watch")
                    .price(199.0)
                    .stock(15)
                    .vendorId("vendor1")
                    .status(ProductStatus.PENDING)
                    .viewCount(0)
                    .build();
        }

        @Test
        @DisplayName("GET /admin/all - ADMIN retrieves all pending products (200)")
        void getAllPendingProducts_asAdmin_success() throws Exception {
            when(productRepository.findByStatus(ProductStatus.PENDING)).thenReturn(List.of(pendingProduct));

            mockMvc.perform(get("/admin/all")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].status").value("PENDING"));
        }

        @Test
        @DisplayName("GET /admin/all - VENDOR is forbidden (403)")
        void getAllPendingProducts_asVendor_forbidden() throws Exception {
            mockMvc.perform(get("/admin/all")
                            .header("Authorization", "Bearer " + vendorToken))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /admin/{productId}/approve - ADMIN approves product (200)")
        void approveProduct_asAdmin_success() throws Exception {
            when(productRepository.findById("prod-pending-1")).thenReturn(Optional.of(pendingProduct));
            when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

            mockMvc.perform(post("/admin/prod-pending-1/approve")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("APPROVED"));
        }

        @Test
        @DisplayName("POST /admin/{productId}/reject - ADMIN rejects product (200)")
        void rejectProduct_asAdmin_success() throws Exception {
            when(productRepository.findById("prod-pending-1")).thenReturn(Optional.of(pendingProduct));
            when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

            mockMvc.perform(post("/admin/prod-pending-1/reject")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("REJECTED"));
        }

        @Test
        @DisplayName("POST /admin/{productId}/approve - CUSTOMER is forbidden (403)")
        void approveProduct_asCustomer_forbidden() throws Exception {
            mockMvc.perform(post("/admin/prod-pending-1/approve")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }
    }

    // =========================================================================
    // 5. RedisController (/redis)
    // =========================================================================
    @Nested
    @DisplayName("RedisController (/redis)")
    class RedisControllerTests {

        @Test
        @DisplayName("GET /redis/popular - cache miss fetches from DB and caches in Redis (200)")
        void getPopularProducts_cacheMiss_success() throws Exception {
            Product popular = Product.builder()
                    .id("prod-pop-1")
                    .name("Top Rated Headphones")
                    .price(149.99)
                    .status(ProductStatus.APPROVED)
                    .viewCount(999)
                    .build();

            when(valueOperations.get("popular_products")).thenReturn(null);
            when(productRepository.findTop100ByStatusOrderByViewCountDesc(ProductStatus.APPROVED))
                    .thenReturn(List.of(popular));

            mockMvc.perform(get("/redis/popular")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].name").value("Top Rated Headphones"));

            verify(valueOperations).set(eq("popular_products"), any(), eq(Duration.ofHours(1)));
        }

        @Test
        @DisplayName("GET /redis/popular - cache hit returns cached list without querying DB (200)")
        void getPopularProducts_cacheHit_success() throws Exception {
            Product cached = Product.builder()
                    .id("prod-cached-1")
                    .name("Cached Laptop")
                    .price(999.0)
                    .status(ProductStatus.APPROVED)
                    .viewCount(500)
                    .build();

            when(valueOperations.get("popular_products")).thenReturn(List.of(cached));

            mockMvc.perform(get("/redis/popular")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].name").value("Cached Laptop"));

            verify(productRepository, never()).findTop100ByStatusOrderByViewCountDesc(any());
        }

        @Test
        @DisplayName("GET /redis/popular - unauthenticated is forbidden (403)")
        void getPopularProducts_unauthenticated_forbidden() throws Exception {
            mockMvc.perform(get("/redis/popular"))
                    .andExpect(status().isForbidden());
        }
    }

    // =========================================================================
    // 6. LowStockScheduler
    // =========================================================================
    @Nested
    @DisplayName("LowStockScheduler")
    class LowStockSchedulerTests {

        @Test
        @DisplayName("LowStockScheduler looks up vendor by username and sends email alert")
        void checkLowStockScheduler_findsVendorByUsernameAndEmails() {
            Product lowStock = Product.builder()
                    .id("prod-low-1")
                    .name("USB-C Cable")
                    .stock(3)
                    .vendorId("vendor1")
                    .status(ProductStatus.APPROVED)
                    .build();

            when(productRepository.findByStockLessThanAndStatus(10, ProductStatus.APPROVED))
                    .thenReturn(List.of(lowStock));

            lowStockScheduler.checkLowStockScheduler();

            verify(userRepository).findByUserName("vendor1");
            verify(javaMailSender).send(any(SimpleMailMessage.class));
        }
    }

    // =========================================================================
    // 7. OpenAPI JSON & Swagger UI
    // =========================================================================
    @Nested
    @DisplayName("OpenAPI / Swagger Documentation")
    class OpenApiDocumentationTests {

        @Test
        @DisplayName("GET /v3/api-docs - publicly returns OpenAPI 3 JSON with all API paths and bearerAuth scheme")
        void openApiJson_publiclyAccessible() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.openapi", org.hamcrest.Matchers.startsWith("3.")))
                    .andExpect(jsonPath("$.info.title").value("Ecommerce Cloud API"))
                    .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                    .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                    .andExpect(jsonPath("$.paths['/public/login']").exists())
                    .andExpect(jsonPath("$.paths['/vendor/product']").exists())
                    .andExpect(jsonPath("$.paths['/admin/all']").exists())
                    .andExpect(jsonPath("$.paths['/category']").exists())
                    .andExpect(jsonPath("$.paths['/redis/popular']").exists());
        }

        @Test
        @DisplayName("GET /swagger-ui/index.html - publicly serves Swagger UI")
        void swaggerUi_publiclyAccessible() throws Exception {
            mockMvc.perform(get("/swagger-ui/index.html"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Swagger UI")));
        }
    }
}

package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.DTO.ProductRequest;
import com.sudarshangc.EcommerceApp.DTO.ProductUpdateRequest;
import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/vendor/product")
public class ProductController {



    @Autowired
    private ProductService productService;

    @Tag(name = "3. Vendor Product Management")
    @Operation(summary = "Create a new product", description = "Uploads product images to Cloudinary and creates a new product in PENDING status awaiting admin approval. Restricted to VENDOR role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created in PENDING status"),
            @ApiResponse(responseCode = "403", description = "Forbidden — VENDOR role required"),
            @ApiResponse(responseCode = "500", description = "Image upload to Cloudinary failed")
    })
    @PreAuthorize("hasRole('VENDOR')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Product> createProduct(
            @Parameter(description = "Product metadata JSON") @RequestPart("data") ProductRequest request,
            @Parameter(description = "One or more product image files") @RequestPart("images") List<MultipartFile> images,
            Authentication auth){

      String vendorId=  auth.getName();
     Product product = productService.createProduct(request,images,vendorId);

      return ResponseEntity.status(HttpStatus.CREATED).body(product);

    }

    @Tag(name = "3. Vendor Product Management")
    @Operation(summary = "Update a vendor's own product", description = "Updates name, description, price, and/or stock of an existing product owned by the authenticated vendor. Restricted to VENDOR role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — VENDOR role required and must own the product"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @PreAuthorize("hasRole('VENDOR')")
    @PostMapping("{productId}")
    public ResponseEntity<Product> updateProduct(
            @Parameter(description = "ID of the product to update") @PathVariable String productId,
            @RequestBody ProductUpdateRequest request,
            Authentication auth){
        String vendorId = auth.getName();
        Product product = productService.updateProduct(productId, request, vendorId);
        return ResponseEntity.ok(product);

    }

    @Tag(name = "3. Vendor Product Management")
    @Operation(summary = "Delete a vendor's own product", description = "Permanently deletes a product owned by the authenticated vendor. Restricted to VENDOR role.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — VENDOR role required and must own the product"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @DeleteMapping("{productId}")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "ID of the product to delete") @PathVariable String productId,
            Authentication auth){
        String vendorId = auth.getName();
        productService.deleteProduct(productId,vendorId);
        return ResponseEntity.noContent().build();
    }

    @Tag(name = "5. Customer Storefront & Discovery")
    @Operation(summary = "Get product details", description = "Fetches a single product by ID and increments its viewCount for popularity tracking. Requires authentication.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product details retrieved"),
            @ApiResponse(responseCode = "403", description = "Forbidden — Authentication required"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @GetMapping("/details/{productId}")
    public ResponseEntity<Product> getProduct(@Parameter(description = "ID of the product") @PathVariable String productId){
        Product product = productService.getProductById(productId);
        return ResponseEntity.ok(product);
    }

    @Tag(name = "5. Customer Storefront & Discovery")
    @Operation(summary = "List approved products with filters", description = "Returns a paginated list of APPROVED products sorted by newest first, with optional category, price range, and in-stock filters.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paginated approved products retrieved"),
            @ApiResponse(responseCode = "403", description = "Forbidden — Authentication required")
    })
    @GetMapping
    public ResponseEntity<Page<Product>> listProducts(
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "Filter by category ID") @RequestParam(required = false) String category,
            @Parameter(description = "Minimum price filter (inclusive)") @RequestParam(required = false) Double minPrice,
            @Parameter(description = "Maximum price filter (inclusive)") @RequestParam(required = false) Double maxPrice,
            @Parameter(description = "If true, returns only products with stock > 0") @RequestParam(required = false) Boolean inStock
     ){
        Page<Product> products = productService.listProducts(page, size, category, minPrice, maxPrice, inStock);
        return ResponseEntity.ok(products);
    }

    @Tag(name = "5. Customer Storefront & Discovery")
    @Operation(summary = "Search products by keyword", description = "Performs a MongoDB full-text search across product names and descriptions with pagination.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching products retrieved"),
            @ApiResponse(responseCode = "403", description = "Forbidden — Authentication required")
    })
    @GetMapping("/search")
    public ResponseEntity<Page<Product>> searchProduct(
            @Parameter(description = "Search keyword") @RequestParam String keyWord,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "10") Integer size){
        Page<Product> products = productService.searchProduct(keyWord, page, size);
        return ResponseEntity.ok(products);
    }

    @Tag(name = "3. Vendor Product Management")
    @Operation(summary = "List authenticated vendor's products", description = "Returns a paginated list of all products (regardless of moderation status) belonging to the authenticated vendor. Restricted to VENDOR role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vendor products retrieved"),
            @ApiResponse(responseCode = "403", description = "Forbidden — VENDOR role required")
    })
    @GetMapping("/product")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<Page<Product>> getProductsByVendorId(
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "10") Integer size,
            Authentication auth){
        String vendor = auth.getName();
        Page<Product> products = productService.getProductsByVendor(page, size, vendor);
        return ResponseEntity.ok(products);
    }
}

package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.DTO.ProductRequest;
import com.sudarshangc.EcommerceApp.DTO.ProductUpdateRequest;
import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Service.ProductService;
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

    //create product
//   @PreAuthorize("hasRole('VENDOR')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Product> createProduct(@RequestPart("data")ProductRequest request, @RequestPart("images")List<MultipartFile> images, Authentication auth){

      String vendorId=  auth.getName();
     Product product = productService.createProduct(request,images,vendorId);

      return ResponseEntity.status(HttpStatus.CREATED).body(product);

    }

    //update product
    @PreAuthorize("hasRole('VENDOR')")
    @PostMapping("{productId}")
    public ResponseEntity<Product> updateProduct(@PathVariable String productId, @RequestBody ProductUpdateRequest request,Authentication auth){
        String vendorId = auth.getName();
        Product product = productService.updateProduct(productId, request, vendorId);
        return ResponseEntity.ok(product);

    }

    //delete product(only vendor  )
    @DeleteMapping("{productId}")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<Void> deleteProduct(@PathVariable String productId,Authentication auth){
        String vendorId = auth.getName();
        productService.deleteProduct(productId,vendorId);
        return ResponseEntity.noContent().build();
    }

    //get product details
    @GetMapping("/details/{productId}")
    public ResponseEntity<Product> getProduct(@PathVariable String productId){
        Product product = productService.getProductById(productId);
        return ResponseEntity.ok(product);
    }

   //List products (with filters)
    @GetMapping
    public ResponseEntity<Page<Product>> listProducts(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Boolean inStock
     ){
        Page<Product> products = productService.listProducts(page, size, category, minPrice, maxPrice, inStock);
        return ResponseEntity.ok(products);
    }

    //search product
    @GetMapping("/search")
    public ResponseEntity<Page<Product>> searchProduct(@RequestParam String keyWord,@RequestParam(defaultValue = "0") Integer page,@RequestParam(defaultValue = "10") Integer size){
        Page<Product> products = productService.searchProduct(keyWord, page, size);
        return ResponseEntity.ok(products);
    }
//get products by vendorId
    @GetMapping("/product")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<Page<Product>> getProductsByVendorId(@RequestParam(defaultValue = "0")Integer page, @RequestParam(defaultValue = "10")Integer size, Authentication auth){
        String vendor = auth.getName();
        Page<Product> products = productService.getProductsByVendor(page, size, vendor);
        return ResponseEntity.ok(products);
    }
}

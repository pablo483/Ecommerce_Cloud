package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Service.AdminService;
import com.sudarshangc.EcommerceApp.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")//testing garnu xa all
public class AdminController {

    @Autowired
    private AdminService adminService;

    //Approve a product (only admin)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("{productId}/approve")
    public ResponseEntity<Product> approveProduct(@PathVariable String productId){
        Product product = adminService.approveRequest(productId);
        return ResponseEntity.ok(product);
    }

    //Reject a product
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("{productId}/reject")
    public ResponseEntity<Product> rejectProduct(@PathVariable String productId){
        Product product = adminService.rejectProduct(productId);
        return ResponseEntity.ok(product);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<Product>> getAllPendingProduct(){
        List<Product> products = adminService.getAllPendingProduct();
        return ResponseEntity.ok(products);
    }
}

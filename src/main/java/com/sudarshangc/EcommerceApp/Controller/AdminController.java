package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@Tag(name = "4. Admin Moderation")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Operation(summary = "Approve a pending product", description = "Transitions a product's status to APPROVED so it becomes visible in the catalog. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product approved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("{productId}/approve")
    public ResponseEntity<Product> approveProduct(@Parameter(description = "ID of the product to approve") @PathVariable String productId){
        Product product = adminService.approveRequest(productId);
        return ResponseEntity.ok(product);
    }

    @Operation(summary = "Reject a pending product", description = "Transitions a product's status to REJECTED. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product rejected successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("{productId}/reject")
    public ResponseEntity<Product> rejectProduct(@Parameter(description = "ID of the product to reject") @PathVariable String productId){
        Product product = adminService.rejectProduct(productId);
        return ResponseEntity.ok(product);
    }

    @Operation(summary = "List all pending products", description = "Returns all vendor products currently in PENDING status awaiting moderation. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pending products retrieved"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<Product>> getAllPendingProduct(){
        List<Product> products = adminService.getAllPendingProduct();
        return ResponseEntity.ok(products);
    }
}

package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.DTO.CategoryRequest;
import com.sudarshangc.EcommerceApp.Entity.Category;
import com.sudarshangc.EcommerceApp.Service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@Tag(name = "2. Categories (Admin Setup)")
public class CategoryController {//all test done with role

@Autowired
    private CategoryService categoryService;

    @Operation(summary = "Create a product category", description = "Creates a new unique product category. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category created successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required"),
            @ApiResponse(responseCode = "409", description = "Category with this name already exists")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> createCategory(@RequestBody CategoryRequest request){
        Category category = categoryService.createCategory(request);
        return ResponseEntity.ok(category);
    }

    @Operation(summary = "List all categories", description = "Returns all product categories. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categories retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Category>> getAllCategory(){
        List<Category> category = categoryService.getAllCategory();
        return ResponseEntity.ok(category);
    }

    @Operation(summary = "Delete a category by ID", description = "Deletes a product category by its ID. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{category}")
    public ResponseEntity<Void> deleteCategory(@Parameter(description = "ID of the category to delete") @PathVariable String category){
         categoryService.deleteCategoryById(category);
         return new ResponseEntity<>(HttpStatus.OK);
   }
}

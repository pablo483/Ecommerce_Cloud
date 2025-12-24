package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.DTO.CategoryRequest;
import com.sudarshangc.EcommerceApp.Entity.Category;
import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {//all test done with role

@Autowired
    private CategoryService categoryService;

//Admin can create catagory
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> createCategory(@RequestBody CategoryRequest request){
        Category category = categoryService.createCategory(request);
        return ResponseEntity.ok(category);
    }


    //get all categories
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Category>> getAllCategory(){
        List<Category> category = categoryService.getAllCategory();
        return ResponseEntity.ok(category);
    }
    @PreAuthorize("hasRole('ADMIN')")
   @DeleteMapping("/{category}")
    public ResponseEntity<Void> deleteCategory(@PathVariable String category){
         categoryService.deleteCategoryById(category);
         return new ResponseEntity<>(HttpStatus.OK);
   }
}

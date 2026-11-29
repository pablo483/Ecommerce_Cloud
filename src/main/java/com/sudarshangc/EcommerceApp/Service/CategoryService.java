package com.sudarshangc.EcommerceApp.Service;

import com.sudarshangc.EcommerceApp.DTO.CategoryRequest;
import com.sudarshangc.EcommerceApp.Entity.Category;
import com.sudarshangc.EcommerceApp.Exception.ConflictException;
import com.sudarshangc.EcommerceApp.Repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public Category createCategory(CategoryRequest request ){

        if (categoryRepository.existsByName(request.getName())){
            throw new ConflictException("Category with this name already exist");
        }
        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .createdAt(LocalDateTime.now())
                .build();
        return categoryRepository.save(category);
    }

    public List<Category> getAllCategory(){
        return categoryRepository.findAll();
    }

    public void deleteCategoryById(String categoryId){

//        Optional<Category> category = categoryRepository.findById(categoryId);
//        if (category!=null){
//            category.get
//        }
        categoryRepository.deleteById(categoryId);
    }

}

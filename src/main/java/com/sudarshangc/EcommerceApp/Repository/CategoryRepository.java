package com.sudarshangc.EcommerceApp.Repository;

import com.sudarshangc.EcommerceApp.Entity.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategoryRepository extends MongoRepository<Category,String> {

    boolean existsByName(String name);
}

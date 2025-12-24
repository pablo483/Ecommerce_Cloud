package com.sudarshangc.EcommerceApp.Repository;

import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Enum.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product,String> {

    Page<Product> findByCategoryIdAndStatus(String categoryId, ProductStatus status, Pageable pageable);

    Page<Product> findByPriceBetweenAndStatus(Double min,Double max,ProductStatus status,Pageable pageable);

    Page<Product> findByVendorId(String vendorId,Pageable pageable);

    Page<Product> findByStatus(ProductStatus status,Pageable pageable);

    //get all products in List(for Admin)
    List<Product> findByStatus(ProductStatus status);

    // MongoDB text search
    @Query("{ $text: { $search: ?0 } }")
    Page<Product> search(String text,Pageable pageable);

    List<Product> findTop100ByStatusOrderByViewCountDesc(ProductStatus status);

    //for scheduled low stock scheduling
    List<Product> findByStockLessThanAndStatus(int stock,ProductStatus status);
}

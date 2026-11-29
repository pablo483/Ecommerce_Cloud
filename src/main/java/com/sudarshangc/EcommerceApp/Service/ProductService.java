package com.sudarshangc.EcommerceApp.Service;

import com.sudarshangc.EcommerceApp.DTO.ProductRequest;
import com.sudarshangc.EcommerceApp.DTO.ProductUpdateRequest;
import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Enum.ProductStatus;
import com.sudarshangc.EcommerceApp.Exception.ForbiddenOperationException;
import com.sudarshangc.EcommerceApp.Exception.ResourceNotFoundException;
import com.sudarshangc.EcommerceApp.Repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ProductService {//all pass testing

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public Product createProduct(ProductRequest request, List<MultipartFile> images,String vendorId){//add vendorId in param

        List<String> imageUrls = fileStorageService.saveImages(images);

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .categoryId(request.getCategoryId())
                .vendorId(vendorId)
                .imageUrls(imageUrls)
                .status(ProductStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .viewCount(0)
                .build();

       return productRepository.save(product);

    }

    //update prodoct id (only vendor can update their own product)
    public Product updateProduct(String productId, ProductUpdateRequest request,String vendorId){
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!product.getVendorId().equals(vendorId)){
            throw new ForbiddenOperationException("You can only update your own products");
        }
       if (request.getName()!=null){product.setName(request.getName());}
        if (request.getDescription()!=null) {product.setDescription(request.getDescription());}
        if (request.getPrice()!=null)  {product.setPrice(request.getPrice());}
        if (request.getStock()!=null)  {product.setStock(request.getStock());}

        product.setUpdatedAt(LocalDateTime.now());
        return productRepository.save(product);

    }

    //delete product(vendor can their own product)
    public void deleteProduct(String productId,String vendorId){
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!product.getVendorId().equals(vendorId)){
            throw new ForbiddenOperationException("You can only delete your own product");
        }
        productRepository.delete(product);
    }

  //get product By ProductId
    public Product getProductById(String productId){
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        int currentViews = product.getViewCount() != null ? product.getViewCount() : 0;
        product.setViewCount(currentViews + 1);
        productRepository.save(product);
        return product;
    }

    //list products with filtering and pagination
    public Page<Product> listProducts(Integer page,Integer size,String categoryId,Double minPrice,Double maxPrice,Boolean inStock){
        Pageable pageable= PageRequest.of(page,size, Sort.by("createdAt").descending());
        Page<Product> productPage;
        if (categoryId!=null){
             productPage = productRepository.findByCategoryIdAndStatus(categoryId, ProductStatus.APPROVED, pageable);
        }else {
             productPage = productRepository.findByStatus(ProductStatus.APPROVED, pageable);

        }
        // 2. Defensive Check: If productPage is null (rare) or empty, return immediately
        if(productPage==null||productPage.isEmpty()){
            return Page.empty(pageable);
        }

        List<Product> filteredList = productPage.getContent().stream()
                .filter(Objects::nonNull) // Ensure the product itself isn't null
                .filter(product -> {
                    // Handle cases where price might be missing in the DB record
                    Double price = product.getPrice();
                    if (price==null &&(minPrice!=null || maxPrice!=null))return false;

                    boolean matchesMin = minPrice == null || price >= minPrice;
                    boolean matchesMax = maxPrice == null || price <= maxPrice;

                    // Handle cases where stock might be null in DB
                    Integer stock =product.getStock();
                    boolean matchesStock= (inStock==null||!inStock||(stock!=null && stock>0));
                    return matchesMin && matchesMax && matchesStock;
                })
                .collect(Collectors.toList());

        boolean hasInMemoryFilters = minPrice != null || maxPrice != null || Boolean.TRUE.equals(inStock);
        long totalElements = hasInMemoryFilters ? filteredList.size() : productPage.getTotalElements();
        return new PageImpl<>(filteredList, pageable, totalElements);

    }

    //search products
    public Page<Product> searchProduct(String keyword,Integer page,Integer size){

      Pageable pageable =  PageRequest.of(page,size,Sort.by("createdAt").descending());
      return productRepository.search(keyword,pageable);
    }

    //List products By Vendor
    public Page<Product> getProductsByVendor(Integer page,Integer size,String vendorId){

        Pageable pageable= PageRequest.of(page,size,Sort.by("createdAt").descending());
       return productRepository.findByVendorId(vendorId,pageable);
    }

}

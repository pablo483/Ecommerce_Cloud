package com.sudarshangc.EcommerceApp.Scheduled;

import com.sudarshangc.EcommerceApp.Entity.Product;
import com.sudarshangc.EcommerceApp.Entity.User;
import com.sudarshangc.EcommerceApp.Enum.ProductStatus;
import com.sudarshangc.EcommerceApp.Repository.ProductRepository;
import com.sudarshangc.EcommerceApp.Repository.UserRepository;
import com.sudarshangc.EcommerceApp.Service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class LowStockScheduler {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;
    //Run every day 9 AM
    @Scheduled(cron = "0 0 9 * * ?")
//    @Scheduled(cron = "0 * * * * ?")//every minute
    public void checkLowStockScheduler(){
        List<Product> lowStockProducts = productRepository.findByStockLessThanAndStatus(10, ProductStatus.APPROVED);

        for (Product product : lowStockProducts) {
            User vendor = userRepository.findByUserName(product.getVendorId());
            if (vendor == null) {
                log.warn("Vendor '{}' not found for low-stock product '{}'", product.getVendorId(), product.getId());
                continue;
            }
            String subject = "Low stock alert: " + product.getName();
            String body = "Dear " + vendor.getUserName() + ",\n\n"
                    + "Your product '" + product.getName() + "' has low stock (" + product.getStock() + " items remaining).\n"
                    + "Please restock soon.\n\nRegards,\nE-Commerce Team";

            emailService.sentMail(vendor.getEmail(), subject, body);
        }
    }
}

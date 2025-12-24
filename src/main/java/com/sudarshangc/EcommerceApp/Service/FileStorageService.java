package com.sudarshangc.EcommerceApp.Service;

import com.cloudinary.Cloudinary;
import com.sudarshangc.EcommerceApp.Exception.FileUploadException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class FileStorageService {

    @Autowired
    private Cloudinary cloudinary;

    public List<String> saveImages(List<MultipartFile> images){
        List<String> urls=new ArrayList<>();
        for(MultipartFile file:images){
            try {
                Map uploadResult = cloudinary.uploader().upload(
                        file.getBytes(),
                        Map.of(
                                "folder", "products",
                                "resource_type", "image"
                        )
                );
                String imageUrl = uploadResult.get("secure_url").toString();

                    urls.add(imageUrl);
            }catch (Exception e){
                e.printStackTrace();
                throw new FileUploadException("Failed to upload image into cloudinary"+e.getMessage());
            }
        }
        return urls;
    }

}

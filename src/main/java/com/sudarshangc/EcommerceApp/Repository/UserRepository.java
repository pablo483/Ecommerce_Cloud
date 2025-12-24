package com.sudarshangc.EcommerceApp.Repository;

import com.sudarshangc.EcommerceApp.Entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface UserRepository extends MongoRepository<User,String>   {

    User findByUserName(String userName);

    boolean existsByUserName(String userName);

    boolean existsByEmail(String email);

    void deleteByUserName(String username);
}

package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.DTO.AuthRequest;
import com.sudarshangc.EcommerceApp.DTO.AuthResponse;
import com.sudarshangc.EcommerceApp.DTO.SignUpRequest;
import com.sudarshangc.EcommerceApp.Entity.User;
import com.sudarshangc.EcommerceApp.Service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/public")
public class AuthController {//all test done

    @Autowired
    private AuthService authService;


    @PostMapping("/signup")
    public ResponseEntity<String> signupCustomer(@RequestBody SignUpRequest request){
        authService.signupCustomer(request);
        return  ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");

    }



    @PostMapping("/vendor")
    public ResponseEntity<String> signupVendor(@RequestBody SignUpRequest request){
        authService.signupVendor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("User is Successfully registered as Vendor  ");
    }

    @PostMapping("/admin")
    public ResponseEntity<String> signupAdmin(@RequestBody SignUpRequest request){
        authService.signupAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("User is Successfully registered as Admin  ");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request){
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);

    }

    //deleteUserBy username
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{username}")
    public void deleteUserByUserName(@PathVariable String username  ){
        authService.deleteUserByUserName(username);
    }

    //get all users
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUser(){
       return   authService.findAll();
    }

    //get users by username
    @GetMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public User getUserByUserName(@PathVariable String username){
        return authService.findByUserName(username);
    }

    //update username ,password ,email
    @PutMapping
    public ResponseEntity<User> updateUserByUserName(@RequestBody SignUpRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user = authService.updateByUserName(userName, request);
        return  ResponseEntity .status(HttpStatus.OK).body(user);
    }


}

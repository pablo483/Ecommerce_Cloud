package com.sudarshangc.EcommerceApp.Controller;

import com.sudarshangc.EcommerceApp.DTO.AuthRequest;
import com.sudarshangc.EcommerceApp.DTO.AuthResponse;
import com.sudarshangc.EcommerceApp.DTO.SignUpRequest;
import com.sudarshangc.EcommerceApp.Entity.User;
import com.sudarshangc.EcommerceApp.Service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "1. Authentication & Onboarding")
public class AuthController {//all test done

    @Autowired
    private AuthService authService;

    @Operation(summary = "Register a new customer", description = "Creates a new account with the CUSTOMER role. Publicly accessible.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Customer registered successfully"),
            @ApiResponse(responseCode = "409", description = "Username or email already exists")
    })
    @SecurityRequirements
    @PostMapping("/signup")
    public ResponseEntity<String> signupCustomer(@RequestBody SignUpRequest request){
        authService.signupCustomer(request);
        return  ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");

    }

    @Operation(summary = "Register a new vendor", description = "Creates a new account with the VENDOR role. Publicly accessible.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vendor registered successfully"),
            @ApiResponse(responseCode = "409", description = "Username or email already exists")
    })
    @SecurityRequirements
    @PostMapping("/vendor")
    public ResponseEntity<String> signupVendor(@RequestBody SignUpRequest request){
        authService.signupVendor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("User is Successfully registered as Vendor  ");
    }

    @Operation(summary = "Register a new admin", description = "Creates a new account with the ADMIN role. Restricted to existing ADMIN users.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Admin registered successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required"),
            @ApiResponse(responseCode = "409", description = "Username or email already exists")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin")
    public ResponseEntity<String> signupAdmin(@RequestBody SignUpRequest request){
        authService.signupAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("User is Successfully registered as Admin  ");
    }

    @Operation(summary = "Authenticate and obtain JWT token", description = "Validates username/password and returns a signed JWT Bearer token valid for 1 hour.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentication successful, JWT returned"),
            @ApiResponse(responseCode = "401", description = "Invalid username or password")
    })
    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request){
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);

    }

    @Operation(summary = "Delete user by username", description = "Deletes a registered user account by username. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{username}")
    public void deleteUserByUserName(@Parameter(description = "Username of the account to delete") @PathVariable String username){
        authService.deleteUserByUserName(username);
    }

    @Operation(summary = "List all users", description = "Returns all registered users (password hashes are omitted). Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUser(){
       return   authService.findAll();
    }

    @Operation(summary = "Get user by username", description = "Retrieves a single user's details by username. Restricted to ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required")
    })
    @GetMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public User getUserByUserName(@Parameter(description = "Username to look up") @PathVariable String username){
        return authService.findByUserName(username);
    }

    @Operation(summary = "Update current user profile", description = "Updates the authenticated user's username, email, and/or password. Omitted fields remain unchanged.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User profile updated successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden — Authentication required"),
            @ApiResponse(responseCode = "404", description = "Authenticated user not found")
    })
    @PreAuthorize("isAuthenticated()")
    @PutMapping
    public ResponseEntity<User> updateUserByUserName(@RequestBody SignUpRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user = authService.updateByUserName(userName, request);
        return  ResponseEntity .status(HttpStatus.OK).body(user);
    }


}

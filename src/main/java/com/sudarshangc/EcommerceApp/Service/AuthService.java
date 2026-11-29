package com.sudarshangc.EcommerceApp.Service;

import com.sudarshangc.EcommerceApp.DTO.AuthRequest;
import com.sudarshangc.EcommerceApp.DTO.AuthResponse;
import com.sudarshangc.EcommerceApp.DTO.SignUpRequest;
import com.sudarshangc.EcommerceApp.Entity.User;
import com.sudarshangc.EcommerceApp.Enum.Role;
import com.sudarshangc.EcommerceApp.Exception.ConflictException;
import com.sudarshangc.EcommerceApp.Exception.ResourceNotFoundException;
import com.sudarshangc.EcommerceApp.Repository.UserRepository;
import com.sudarshangc.EcommerceApp.Utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    public void signupCustomer(SignUpRequest request) {
        if (userRepository.existsByUserName(request.getUserName()))
            throw new ConflictException("User with this username already exist");

        if (userRepository.existsByEmail(request.getEmail()))
            throw new ConflictException("User with this email already exist");

        if (request.getUserName() != null && request.getPassword() != null) {
            User user = User.builder()
                    .userName(request.getUserName())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .email(request.getEmail())
                    .role(List.of(Role.CUSTOMER))
                    .build();
            userRepository.save(user);
        }
    }

    //signup as vendor role
    public void signupVendor(SignUpRequest request) {
        if (userRepository.existsByUserName(request.getUserName()))
            throw new ConflictException("User with this username already exist");

        if (userRepository.existsByEmail(request.getEmail()))
            throw new ConflictException("User with this email already exist");

        if (request.getUserName() != null && request.getPassword() != null) {
            User user = User.builder()
                    .userName(request.getUserName())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .email(request.getEmail())
                    .role(List.of(Role.VENDOR))
                    .build();
            userRepository.save(user);
        }
    }

    //signup as ADMIN role
    public void signupAdmin(SignUpRequest request) {
        if (userRepository.existsByUserName(request.getUserName()))
            throw new ConflictException("User with this username already exist");

        if (userRepository.existsByEmail(request.getEmail()))
            throw new ConflictException("User with this email already exist");

        if (request.getUserName() != null && request.getPassword() != null) {
            User user = User.builder()
                    .userName(request.getUserName())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .email(request.getEmail())
                    .role(List.of(Role.ADMIN))
                    .build();
            userRepository.save(user);
        }
    }

    public AuthResponse login(AuthRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUserName(), request.getPassword()));
            User user = userRepository.findByUserName(request.getUserName());
            String token = jwtUtils.generateToken(user.getUserName());
            return new AuthResponse(token);
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during login", e);
            throw new RuntimeException("An internal error occurred. Please try again later.");
        }
    }

    public void deleteUserByUserName(String username) {
        User user = userRepository.findByUserName(username);
        if (user != null) {
            userRepository.delete(user);
        }
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findByUserName(String username) {
        return userRepository.findByUserName(username);
    }

    public User updateByUserName(String username, SignUpRequest request) {
        User user = userRepository.findByUserName(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + username);
        }
        if (request != null) {
            if (request.getUserName() != null && !request.getUserName().isEmpty()) {
                user.setUserName(request.getUserName());
            }
            if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                user.setEmail(request.getEmail());
            }
            if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(request.getPassword()));
            }
            userRepository.save(user);
        }
        return user;
    }

}




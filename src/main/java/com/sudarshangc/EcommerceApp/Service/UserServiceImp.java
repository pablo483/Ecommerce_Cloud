package com.sudarshangc.EcommerceApp.Service;

import com.sudarshangc.EcommerceApp.Entity.User;
import com.sudarshangc.EcommerceApp.Enum.Role;
import com.sudarshangc.EcommerceApp.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImp implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUserName(username);

        if (user!=null){
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUserName())
                    .password(user.getPassword())
                   // .roles(user.getRole().toString())

                    .roles(user.getRole().stream()
                            .map(Enum::name)
                            .toArray(String[]::new))
                    .build();
        }
         throw new UsernameNotFoundException("User not found with username");

    }
}

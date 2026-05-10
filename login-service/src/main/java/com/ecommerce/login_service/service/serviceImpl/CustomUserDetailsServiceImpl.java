package com.ecommerce.login_service.service.serviceImpl;

import com.ecommerce.login_service.entity.CustomUserDetails;
import com.ecommerce.login_service.entity.User;
import com.ecommerce.login_service.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserRepo userRepo;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByUsername(username).orElseThrow(()-> new UsernameNotFoundException("User not found"));
        return new CustomUserDetails(
                user.getUsername(),
                user.getPassword(),
                user.getRole()
        );

    }
}

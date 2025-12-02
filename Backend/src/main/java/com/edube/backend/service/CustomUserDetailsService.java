package com.edube.backend.service;

import com.edube.backend.model.User;
import com.edube.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDetails user = userRepository.findByUsernameAndIsActive(username, true).orElse(null);

        if (user == null) {
            User ourUser = userRepository.findByUsernameAndIsActive(username, true).orElse(null);
            if (ourUser != null) {
                return ourUser;
            }
        }

        if (user == null) {
            throw new UsernameNotFoundException("Username not found with username: " + username);
        }

        return user;
    }


}
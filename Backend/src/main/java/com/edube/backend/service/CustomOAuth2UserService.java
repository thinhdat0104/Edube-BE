package com.edube.backend.service;

import com.edube.backend.model.User;
import com.edube.backend.repository.UserRepository;
import com.edube.backend.security.oauth2.CustomOAuth2User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email = Optional.ofNullable(oAuth2User.getAttribute("email")).map(Object::toString).orElse(null);
        String name = Optional.ofNullable(oAuth2User.getAttribute("name")).map(Object::toString).orElse("Google User");
        String picture = Optional.ofNullable(oAuth2User.getAttribute("picture")).map(Object::toString).orElse(null);

        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException("Email not present in Google profile");
        }

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setEmail(email);
            u.setUsername(email);
            u.setFullName(name);
            u.setAvatarUrl(picture);
            u.setIsActive(true);
            u.setIsGoogleAccount(true);
            return userRepository.save(u);
        });
        if (user.getIsGoogleAccount() == null || !user.getIsGoogleAccount()){
            user.setIsGoogleAccount(true);
            userRepository.save(user);
        }

        return new CustomOAuth2User(oAuth2User);
    }
}



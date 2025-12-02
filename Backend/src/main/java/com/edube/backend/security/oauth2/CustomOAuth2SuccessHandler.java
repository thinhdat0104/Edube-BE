package com.edube.backend.security.oauth2;

import com.edube.backend.repository.UserRepository;
import com.edube.backend.util.JWTUtils;
import com.edube.backend.util.RoleGetter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private JWTUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = Objects.requireNonNull(oAuth2User.getAttribute("email"));

        var user = userRepository.findByEmailAndIsActiveAndIsGoogleAccount(email, true, true).orElse(null);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User inactive or not found");
            return;
        }

        String jwt = jwtUtils.generateToken(user);
        String returnRole = RoleGetter.getRoleFromUser(user);

        String redirectUrl = "https://edube-sigma.vercel.app/login?token=" + URLEncoder.encode(jwt, StandardCharsets.UTF_8) +
                            "&role=" + URLEncoder.encode(returnRole, StandardCharsets.UTF_8);;
        response.sendRedirect(redirectUrl);
    }
}



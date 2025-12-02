package com.edube.backend.service;

import com.edube.backend.dto.ChangePasswordRequest;
import com.edube.backend.dto.Response;
import com.edube.backend.dto.UserDto;
import com.edube.backend.model.User;
import com.edube.backend.model.ValidateEntry;
import com.edube.backend.repository.UserRepository;
import com.edube.backend.repository.ValidateEntryRepository;
import com.edube.backend.util.JWTUtils;
import com.edube.backend.util.OtpGenerator;
import com.edube.backend.util.StaticVariables;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JWTUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ValidateEntryRepository validateEntryRepository;

    @Value("${spring.mail.username}")
    private String sender;

    @Autowired
    private JavaMailSender javaMailSender;

    public Response login(Response loginRequest) {
        Response response = new Response();
        try {
            String username = loginRequest.getUsername().trim();
            String userNameDB = Objects.requireNonNull(userRepository.findByUsernameAndIsActive(username, true).orElse(null)).getUsername().trim();

            if (!username.equals(userNameDB) || loginRequest.getPassword().isEmpty()) {
                response.setStatusCode(400);
                System.out.println("Incorrect Username or Password");
                return response;
            }
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            loginRequest.getPassword()));
            var user = userRepository.findByUsernameAndIsActive(username, true).orElse(null);
            if (user == null) {
                throw new NullPointerException("User not found");
            }

            var jwtToken = jwtUtils.generateToken(user);

            String role = user.getAuthorities().toString();
            if (role.contains("LEARNER")) response.setRole("LEARNER");
            else if (role.contains("ADMIN")) response.setRole("ADMIN");
            else if (role.contains("MENTOR")) response.setRole("MENTOR");
            else if (role.contains("USER")) response.setRole("USER");

            response.setStatusCode(200);
            response.setToken(jwtToken);
            response.setExpirationTime("48 hours");

        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response changePasswordRequest(ChangePasswordRequest changePasswordRequest) {
        Response response = new Response();
        try {
            if (changePasswordRequest.getUsername().isEmpty() || changePasswordRequest.getEmail().isEmpty()) {
                throw new IllegalArgumentException("Username and Email must not be empty");
            }
            User user = userRepository.getUserByUsernameAndEmail(changePasswordRequest.getUsername(),
                                                                    changePasswordRequest.getEmail());
            if (user == null) {
                throw new NullPointerException("User not found");
            }
            ValidateEntry existingEntry = validateEntryRepository.getValidateEntry(
                    changePasswordRequest.getUsername(), changePasswordRequest.getEmail());
            if (existingEntry != null) {
                existingEntry.setIsUsed(true);
                existingEntry.setOtp(null);
                validateEntryRepository.save(existingEntry);
            }
            ValidateEntry validateEntry = new ValidateEntry();
            validateEntry.setUser(user);
            validateEntry.setOtp(OtpGenerator.generateOTP());
            validateEntry.setExpiryDate(LocalDateTime.now().plusMinutes(10));
            validateEntryRepository.save(validateEntry);

            if (validateEntry.getId() > 0) {
                String subject = "[Edube] Yêu cầu đổi mật khẩu";
                String html = StaticVariables.CHANGE_PASSWORD_TEMPLATE.replace("{OTP}", validateEntry.getOtp());
                sendHtml(validateEntry.getUser().getEmail(), subject, html);
                response.setStatusCode(200);
                response.setMessage("OTP generated successfully");
            } else throw new Exception("Could not generate OTP");
        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    public Response changePassword(ChangePasswordRequest changePasswordRequest) {
        Response response = new Response();
        try {
            if (changePasswordRequest.getUsername().isEmpty() || changePasswordRequest.getEmail().isEmpty()
                    || changePasswordRequest.getOtp().isEmpty() || changePasswordRequest.getNewPassword().isEmpty()) {
                throw new IllegalArgumentException("Username, Email, OTP and New Password must not be empty");
            }
            User user = userRepository.getUserByUsernameAndEmail(changePasswordRequest.getUsername(),
                                                                    changePasswordRequest.getEmail());
            if (user == null) {
                throw new NullPointerException("User not found");
            }

            ValidateEntry validateEntry = validateEntryRepository.findByUserIdAndOtpAndIsUsed(user.getId(),
                                                changePasswordRequest.getOtp(), false);
            if (validateEntry == null) {
                throw new IllegalArgumentException("Invalid OTP");
            }
            if (validateEntry.getExpiryDate().isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("OTP has expired");
            }

            user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
            userRepository.save(user);

            validateEntry.setIsUsed(true);
            validateEntry.setOtp(null);
            validateEntryRepository.save(validateEntry);

            response.setStatusCode(200);
            response.setMessage("Password changed successfully");

        } catch (Exception e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    @Async
    public void sendHtml(String to, String subject, String htmlBody) {
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            helper.setFrom(sender);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            javaMailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

package com.edube.backend.controller;

import com.edube.backend.dto.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/oauth2")
public class OAuth2Controller {

    @GetMapping("/success")
    public ResponseEntity<Response> success(@RequestParam("token") String token,
                                            @RequestParam("role") String role) {
        Response res = new Response();
        res.setStatusCode(200);
        res.setToken(token);
        res.setExpirationTime("48 hours");
        res.setRole(role);
        return ResponseEntity.ok(res);
    }
}



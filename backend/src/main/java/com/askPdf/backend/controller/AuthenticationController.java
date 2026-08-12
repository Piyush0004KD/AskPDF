package com.askPdf.backend.controller;

import com.askPdf.backend.dto.AuthenticationRequest;
import com.askPdf.backend.dto.AuthenticationResponse;
import com.askPdf.backend.dto.RegisterRequest;
import com.askPdf.backend.services.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticationController {

    private final AuthenticationService service;

@PostMapping("/register")
public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody RegisterRequest request){
    AuthenticationResponse response = service.register(request);
    return ResponseEntity.ok(response);
}

@PostMapping("/login")
public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody AuthenticationRequest request){

    AuthenticationResponse response= service.login(request);
    return ResponseEntity.ok(response);

}

}

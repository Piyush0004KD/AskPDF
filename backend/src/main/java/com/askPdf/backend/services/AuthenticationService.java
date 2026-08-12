package com.askPdf.backend.services;

import com.askPdf.backend.dto.AuthenticationRequest;
import com.askPdf.backend.dto.AuthenticationResponse;
import com.askPdf.backend.dto.RegisterRequest;
import com.askPdf.backend.entity.User;
import com.askPdf.backend.exception.BadRequestException;
import com.askPdf.backend.exception.InvalidCredentialsException;
import com.askPdf.backend.jwt.JwtService;
import com.askPdf.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthenticationResponse register(RegisterRequest request){

        if(userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new BadRequestException("Email already Registered");
        }

        User newUser = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(newUser);
        String token = jwtService.generateToken(request.getEmail());

        return new AuthenticationResponse(token);
    }


    public AuthenticationResponse login(AuthenticationRequest request){
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("No User Exist"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid Password");
        }


        String token = jwtService.generateToken(request.getEmail());

        return new AuthenticationResponse(token);
    }

}

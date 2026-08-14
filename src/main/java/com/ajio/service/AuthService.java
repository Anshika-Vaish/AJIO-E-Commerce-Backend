package com.ajio.service;


import com.ajio.dto.AuthResponse;
import com.ajio.dto.LoginRequest;
import com.ajio.dto.RegisterRequest;
import com.ajio.entity.Address;
import com.ajio.entity.User;
import com.ajio.enums.Role;
import com.ajio.respository.UserRepository;
import com.ajio.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    private final JwtService jwtService;

    private final AuthenticationManager authenticationManager;

    public String register(RegisterRequest request) {

        User user = new User();

        user.setName(request.getName());

        user.setEmail(request.getEmail());

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(Role.CUSTOMER);

        List<Address> addresses = request.getAddresses()
                .stream()
                .map(addressRequest -> Address.builder()
                        .fullName(addressRequest.getFullName())
                        .phoneNumber(addressRequest.getPhoneNumber())
                        .addressLine1(addressRequest.getAddressLine1())
                        .addressLine2(addressRequest.getAddressLine2())
                        .city(addressRequest.getCity())
                        .state(addressRequest.getState())
                        .country(addressRequest.getCountry())
                        .postalCode(addressRequest.getPostalCode())
                        .addressType(addressRequest.getAddressType())
                        .isDefault(addressRequest.getIsDefault())
                        .user(user)
                        .build())
                .toList();

        user.setAddresses(addresses);
        
        userRepository.save(user);

        return "User Registered Successfully";
    }

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(token);
    }

}

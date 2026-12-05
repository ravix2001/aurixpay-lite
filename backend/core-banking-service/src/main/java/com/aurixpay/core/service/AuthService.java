package com.aurixpay.core.service;

import com.aurixpay.core.dto.AuthResponse;
import com.aurixpay.core.dto.AuthDTO;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.enums.EUserRole;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.UserRepository;
import com.aurixpay.core.utils.CommonValidator;
import com.aurixpay.core.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountService accountService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(AuthDTO request) {

        CommonValidator.validateAuth(request);
        CommonValidator.validatePhoneNo(request.getPhoneNumber());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BadRequestException("Phone number already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(EUserRole.CUSTOMER);
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        accountService.createAccount(savedUser);

        String token = jwtUtil.generateToken(savedUser);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setUserId(user.getId());
        authResponse.setEmail(user.getEmail());
        authResponse.setRole(user.getRole().name());
        authResponse.setAccessToken(token);

        return authResponse;
    }

    public AuthResponse login(AuthDTO request) {

        CommonValidator.validateAuth(request);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!user.isEnabled()
                || !passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        )) {
            throw new BadRequestException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setUserId(user.getId());
        authResponse.setFullName(user.getFullName());
        authResponse.setEmail(user.getEmail());
        authResponse.setRole(user.getRole().name());
        authResponse.setAccessToken(token);

        return authResponse;
    }
}
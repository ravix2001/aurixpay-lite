package com.aurixpay.core.service;

import com.aurixpay.core.dto.AuthDTO;
import com.aurixpay.core.dto.UserDTO;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.UserRepository;
import com.aurixpay.core.utils.CommonMethods;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDTO getMyProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));
        return mapToUserDTO(user);
    }

    public UserDTO updateUser(String email, UserDTO request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (!CommonMethods.isEmpty(request.getFullName())) {
            user.setFullName(request.getFullName());
        }

        if (!CommonMethods.isEmpty(request.getEmail())
                && !user.getEmail().equals(request.getEmail())) {

            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("Email already registered");
            }

            user.setEmail(request.getEmail());
        }

        if (!CommonMethods.isEmpty(request.getPhoneNumber())
                && !user.getPhoneNumber().equals(request.getPhoneNumber())) {

            if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                throw new BadRequestException("Phone number already registered");
            }

            user.setPhoneNumber(request.getPhoneNumber());
        }

        userRepository.save(user);

        return mapToUserDTO(user);

    }

    public Map<String, String> updatePassword(String email, AuthDTO request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (!CommonMethods.isEmpty(request.getPassword())) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        userRepository.save(user);
        return Map.of("message", "Password updated successfully");
    }

    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User not found"));
        user.setEnabled(false);
        userRepository.save(user);
    }

    private UserDTO mapToUserDTO(User user) {
        UserDTO response = new UserDTO();
        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setEnabled(user.isEnabled());
        return response;
    }
}

package com.aurixpay.core.controller;

import com.aurixpay.core.dto.AuthDTO;
import com.aurixpay.core.dto.UserDTO;
import com.aurixpay.core.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getMyProfile(Principal principal) {
        return ResponseEntity.ok(userService.getMyProfile(principal.getName()));
    }

    @PutMapping("/update")
    public ResponseEntity<UserDTO> update(Principal principal, @RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(userService.updateUser(principal.getName(), userDTO));
    }

    @PutMapping("/update-password")
    public ResponseEntity<Map<String, String>> updatePassword(Principal principal, @RequestBody AuthDTO userDTO) {
        return ResponseEntity.ok(userService.updatePassword(principal.getName(), userDTO));
    }

    //Later we will move it to staff controller if required
//    @DeleteMapping("/{id}")
//    public ResponseEntity<?> deleteUser(@PathVariable UUID id) {
//        userService.deleteUser(id);
//        return ResponseEntity.ok().build();
//    }
}

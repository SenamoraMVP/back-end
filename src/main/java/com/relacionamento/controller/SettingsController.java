package com.relacionamento.controller;

import com.relacionamento.dto.PasswordDTO;
import com.relacionamento.service.AuthService;
import com.relacionamento.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
@Tag(name = "Configurações")
public class SettingsController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    // Alterar senha -> 204 No Content
    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@RequestHeader(value = "token", required = false) String token,
                                               @RequestBody PasswordDTO dto) {
        Long userId = authService.requireUser(token);
        userService.changePassword(userId, dto);
        return ResponseEntity.noContent().build();
    }

    // Excluir conta -> 204 No Content
    @DeleteMapping("/account")
    public ResponseEntity<Void> deleteAccount(@RequestHeader(value = "token", required = false) String token) {
        Long userId = authService.requireUser(token);
        userService.deleteAccount(userId);
        return ResponseEntity.noContent().build();
    }
}

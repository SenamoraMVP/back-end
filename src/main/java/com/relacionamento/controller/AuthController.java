package com.relacionamento.controller;

import com.relacionamento.dto.LoginDTO;
import com.relacionamento.dto.LoginResponseDTO;
import com.relacionamento.dto.RegisterDTO;
import com.relacionamento.model.User;
import com.relacionamento.service.AuthService;
import com.relacionamento.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação (cadastro e login)")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    // RF01 - Cadastro -> 201 Created
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody RegisterDTO dto) {
        User user = userService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    // RF02 - Login -> 200 OK
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginDTO dto) {
        return ResponseEntity.ok(userService.login(dto));
    }

    // Encerrar sessão -> 204 No Content
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "token", required = false) String token) {
        authService.requireUser(token);
        authService.remove(token);
        return ResponseEntity.noContent().build();
    }
}

package com.relacionamento.controller;

import com.relacionamento.dto.DashboardDTO;
import com.relacionamento.dto.LoginDTO;
import com.relacionamento.dto.LoginResponseDTO;
import com.relacionamento.model.User;
import com.relacionamento.model.UserMatch;
import com.relacionamento.service.AdminService;
import com.relacionamento.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administrador")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginDTO dto) {
        return ResponseEntity.ok(adminService.login(dto));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> dashboard(
            @RequestHeader(value = "token", required = false) String token) {
        authService.requireAdmin(token);
        return ResponseEntity.ok(adminService.dashboard());
    }

    // Listar usuários
    @GetMapping("/users")
    public ResponseEntity<List<User>> listUsers(
            @RequestHeader(value = "token", required = false) String token) {
        authService.requireAdmin(token);
        return ResponseEntity.ok(adminService.listUsers());
    }

    // Visualizar matches
    @GetMapping("/matches")
    public ResponseEntity<List<UserMatch>> listMatches(
            @RequestHeader(value = "token", required = false) String token) {
        authService.requireAdmin(token);
        return ResponseEntity.ok(adminService.listMatches());
    }

    // Alterar status do usuário (ACTIVE ou INACTIVE)
    @PutMapping("/users/{id}/status")
    public ResponseEntity<User> changeStatus(@RequestHeader(value = "token", required = false) String token,
                                             @PathVariable("id") Long id,
                                             @RequestParam("status") String status) {
        authService.requireAdmin(token);
        return ResponseEntity.ok(adminService.changeStatus(id, status));
    }
}

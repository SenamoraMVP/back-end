package com.relacionamento.controller;

import com.relacionamento.dto.PreferenceDTO;
import com.relacionamento.dto.ProfileDTO;
import com.relacionamento.model.Preference;
import com.relacionamento.model.User;
import com.relacionamento.service.AuthService;
import com.relacionamento.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Perfil, preferências e foto")
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(@RequestHeader(value = "token", required = false) String token) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(userService.findUser(userId));
    }

    // RF03 - Perfil / Editar perfil
    @PutMapping("/profile")
    public ResponseEntity<User> updateProfile(@RequestHeader(value = "token", required = false) String token,
                                              @RequestBody ProfileDTO dto) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(userService.updateProfile(userId, dto));
    }

    @GetMapping("/profile/preferences")
    public ResponseEntity<Preference> getPreferences(
            @RequestHeader(value = "token", required = false) String token) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(userService.getPreferences(userId));
    }

    @PutMapping("/profile/preferences")
    public ResponseEntity<Preference> updatePreferences(
            @RequestHeader(value = "token", required = false) String token,
            @RequestBody PreferenceDTO dto) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(userService.updatePreferences(userId, dto));
    }

    // RF04 - Adicionar ou alterar a foto
    @PostMapping(value = "/profile/photo", consumes = "multipart/form-data")
    public ResponseEntity<User> savePhoto(@RequestHeader(value = "token", required = false) String token,
                                          @RequestParam("file") MultipartFile file) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(userService.savePhoto(userId, file));
    }

    // RF04 - Remover a foto -> 204 No Content
    @DeleteMapping("/profile/photo")
    public ResponseEntity<Void> removePhoto(@RequestHeader(value = "token", required = false) String token) {
        Long userId = authService.requireUser(token);
        userService.removePhoto(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/interests")
    public ResponseEntity<List<String>> listInterests(
            @RequestHeader(value = "token", required = false) String token) {
        authService.requireUser(token);
        return ResponseEntity.ok(userService.listInterests());
    }
}

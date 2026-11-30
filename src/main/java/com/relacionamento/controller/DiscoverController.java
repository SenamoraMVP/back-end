package com.relacionamento.controller;

import com.relacionamento.dto.LikeResultDTO;
import com.relacionamento.dto.MatchDTO;
import com.relacionamento.dto.PublicProfileDTO;
import com.relacionamento.service.AuthService;
import com.relacionamento.service.SocialService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Descobrir pessoas e matches")
public class DiscoverController {

    @Autowired
    private SocialService socialService;

    @Autowired
    private AuthService authService;

    // RF05 - Descobrir pessoas
    @GetMapping("/discover")
    public ResponseEntity<List<PublicProfileDTO>> discover(
            @RequestHeader(value = "token", required = false) String token) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(socialService.discover(userId));
    }

    // Curtir
    @PostMapping("/discover/{id}/like")
    public ResponseEntity<LikeResultDTO> like(@RequestHeader(value = "token", required = false) String token,
                                              @PathVariable("id") Long id) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(socialService.evaluate(userId, id, "LIKE"));
    }

    // Passar
    @PostMapping("/discover/{id}/pass")
    public ResponseEntity<LikeResultDTO> pass(@RequestHeader(value = "token", required = false) String token,
                                              @PathVariable("id") Long id) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(socialService.evaluate(userId, id, "PASS"));
    }

    // Tela de Matches
    @GetMapping("/matches")
    public ResponseEntity<List<MatchDTO>> matches(
            @RequestHeader(value = "token", required = false) String token) {
        Long userId = authService.requireUser(token);
        return ResponseEntity.ok(socialService.myMatches(userId));
    }
}

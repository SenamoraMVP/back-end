package com.relacionamento.service;

import com.relacionamento.dto.DashboardDTO;
import com.relacionamento.dto.LoginDTO;
import com.relacionamento.dto.LoginResponseDTO;
import com.relacionamento.exception.ApiException;
import com.relacionamento.model.User;
import com.relacionamento.model.UserMatch;
import com.relacionamento.repository.MatchRepository;
import com.relacionamento.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    public LoginResponseDTO login(LoginDTO dto) {
        if (dto.getEmail() == null || dto.getPassword() == null
                || !adminEmail.equalsIgnoreCase(dto.getEmail().trim())
                || !adminPassword.equals(dto.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }
        return new LoginResponseDTO(authService.createAdminToken(), null);
    }

    public DashboardDTO dashboard() {
        return new DashboardDTO(userRepository.count(), matchRepository.count(),
                userRepository.countByStatus("ACTIVE"));
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }

    public List<UserMatch> listMatches() {
        return matchRepository.findAll();
    }

    public User changeStatus(Long id, String status) {
        String newStatus = "";
        if (status != null) {
            newStatus = status.trim().toUpperCase();
        }
        if (!newStatus.equals("ACTIVE") && !newStatus.equals("INACTIVE")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status inválido (ACTIVE ou INACTIVE).");
        }
        User user = userService.findUser(id);
        user.setStatus(newStatus);
        user = userRepository.save(user);
        if (newStatus.equals("INACTIVE")) {
            authService.removeAllFromUser(id);
        }
        return user;
    }
}

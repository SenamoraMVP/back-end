package com.relacionamento.service;

import com.relacionamento.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Guarda as sessões (tokens) em memória. Sem JWT e sem criptografia.
 */
@Service
public class AuthService {

    private Map<String, Long> userTokens = new HashMap<>();
    private List<String> adminTokens = new ArrayList<>();

    // aceita "token" ou "Bearer token"
    private String clean(String header) {
        if (header == null) {
            return null;
        }
        String token = header.trim();
        if (token.startsWith("Bearer ")) {
            token = token.substring(7).trim();
        }
        return token;
    }

    public synchronized String createUserToken(Long userId) {
        String token = UUID.randomUUID().toString();
        userTokens.put(token, userId);
        return token;
    }

    public synchronized String createAdminToken() {
        String token = UUID.randomUUID().toString();
        adminTokens.add(token);
        return token;
    }

    // Devolve o id do usuário logado ou lança 401 (área privada)
    public synchronized Long requireUser(String header) {
        String token = clean(header);
        Long userId = null;
        if (token != null) {
            userId = userTokens.get(token);
        }
        if (userId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Não autenticado ou sessão expirada.");
        }
        return userId;
    }

    // Só o administrador passa; senão lança 401
    public synchronized void requireAdmin(String header) {
        String token = clean(header);
        if (token == null || !adminTokens.contains(token)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Acesso de administrador necessário.");
        }
    }

    public synchronized void remove(String header) {
        String token = clean(header);
        userTokens.remove(token);
        adminTokens.remove(token);
    }

    public synchronized void removeAllFromUser(Long userId) {
        Iterator<Map.Entry<String, Long>> it = userTokens.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Long> entry = it.next();
            if (entry.getValue().equals(userId)) {
                it.remove();
            }
        }
    }
}

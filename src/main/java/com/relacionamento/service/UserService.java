package com.relacionamento.service;

import com.relacionamento.dto.LoginDTO;
import com.relacionamento.dto.LoginResponseDTO;
import com.relacionamento.dto.PasswordDTO;
import com.relacionamento.dto.PreferenceDTO;
import com.relacionamento.dto.ProfileDTO;
import com.relacionamento.dto.RegisterDTO;
import com.relacionamento.exception.ApiException;
import com.relacionamento.model.Interest;
import com.relacionamento.model.Preference;
import com.relacionamento.model.User;
import com.relacionamento.repository.InterestRepository;
import com.relacionamento.repository.LikeRepository;
import com.relacionamento.repository.MatchRepository;
import com.relacionamento.repository.PreferenceRepository;
import com.relacionamento.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class UserService {

    private static final int MIN_AGE = 18;
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PreferenceRepository preferenceRepository;

    @Autowired
    private InterestRepository interestRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private AuthService authService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    // ---------- métodos auxiliares ----------

    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    private ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    public User findUser(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        return user;
    }

    private String validateGender(String value, boolean allowAll) {
        String gender = "";
        if (value != null) {
            gender = value.trim().toUpperCase();
        }
        if (gender.equals("MASCULINO") || gender.equals("FEMININO") || gender.equals("OUTRO")) {
            return gender;
        }
        if (allowAll && gender.equals("TODOS")) {
            return gender;
        }
        if (allowAll) {
            throw badRequest("Gênero inválido (MASCULINO, FEMININO, OUTRO ou TODOS).");
        }
        throw badRequest("Gênero inválido (MASCULINO, FEMININO ou OUTRO).");
    }

    // busca as preferências do usuário; se não existirem, cria o padrão
    private Preference findOrCreatePreference(Long userId) {
        Preference preference = preferenceRepository.findByUserId(userId);
        if (preference == null) {
            preference = new Preference();
            preference.setUserId(userId);
            preference.setPreferredGender("TODOS");
            preference.setMinAge(MIN_AGE);
            preference.setMaxAge(99);
            preference = preferenceRepository.save(preference);
        }
        return preference;
    }

    // ---------- RF01 - Cadastro ----------

    @Transactional
    public User register(RegisterDTO dto) {
        if (isBlank(dto.getName())) {
            throw badRequest("Nome é obrigatório.");
        }
        if (isBlank(dto.getEmail()) || !dto.getEmail().trim().matches(EMAIL_REGEX)) {
            throw badRequest("E-mail obrigatório e válido.");
        }
        String email = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            throw badRequest("A senha deve ter no mínimo 6 caracteres.");
        }
        if (dto.getBirthDate() == null || dto.getBirthDate().isAfter(LocalDate.now())) {
            throw badRequest("Data de nascimento inválida.");
        }

        String gender = validateGender(dto.getGender(), false);

        if (isBlank(dto.getCity())) {
            throw badRequest("Cidade é obrigatória.");
        }
        if (isBlank(dto.getState()) || dto.getState().trim().length() != 2) {
            throw badRequest("UF deve ter 2 letras.");
        }

        User user = new User();
        user.setName(dto.getName().trim());
        user.setEmail(email);
        user.setPassword(dto.getPassword());
        user.setBirthDate(dto.getBirthDate());
        user.setGender(gender);
        user.setCity(dto.getCity().trim());
        user.setState(dto.getState().trim().toUpperCase());

        if (user.getAge() < MIN_AGE) {
            throw badRequest("Idade mínima: " + MIN_AGE + " anos.");
        }

        user = userRepository.save(user);
        findOrCreatePreference(user.getId());
        return user;
    }

    // ---------- RF02 - Login ----------

    public LoginResponseDTO login(LoginDTO dto) {
        if (isBlank(dto.getEmail()) || dto.getPassword() == null) {
            throw badRequest("Informe e-mail e senha.");
        }
        User user = userRepository.findByEmail(dto.getEmail().trim().toLowerCase());
        if (user == null || !user.getPassword().equals(dto.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Conta inativa.");
        }
        String token = authService.createUserToken(user.getId());
        return new LoginResponseDTO(token, user);
    }

    // ---------- RF03 - Perfil ----------

    @Transactional
    public User updateProfile(Long id, ProfileDTO dto) {
        User user = findUser(id);

        if (dto.getName() != null) {
            if (isBlank(dto.getName())) {
                throw badRequest("Nome é obrigatório.");
            }
            user.setName(dto.getName().trim());
        }
        if (dto.getBio() != null) {
            if (dto.getBio().length() > 500) {
                throw badRequest("Bio deve ter no máximo 500 caracteres.");
            }
            user.setBio(dto.getBio().trim());
        }
        if (dto.getCity() != null) {
            if (isBlank(dto.getCity())) {
                throw badRequest("Cidade é obrigatória.");
            }
            user.setCity(dto.getCity().trim());
        }
        if (dto.getState() != null) {
            if (dto.getState().trim().length() != 2) {
                throw badRequest("UF deve ter 2 letras.");
            }
            user.setState(dto.getState().trim().toUpperCase());
        }
        if (dto.getOccupation() != null) {
            user.setOccupation(dto.getOccupation().trim());
        }

        if (dto.getInterests() != null) {
            // 1) limpa a lista e tira repetidos
            List<String> names = new ArrayList<>();
            for (String item : dto.getInterests()) {
                if (item != null && !item.trim().isEmpty()) {
                    String name = item.trim();
                    if (name.length() > 50) {
                        throw badRequest("Interesse muito longo (máximo 50 caracteres).");
                    }
                    boolean repeated = false;
                    for (String existing : names) {
                        if (existing.equalsIgnoreCase(name)) {
                            repeated = true;
                        }
                    }
                    if (!repeated) {
                        names.add(name);
                    }
                }
            }
            // 2) busca cada interesse no banco; se não existir, cria
            Set<Interest> newInterests = new HashSet<>();
            for (String name : names) {
                Interest interest = interestRepository.findByName(name);
                if (interest == null) {
                    interest = new Interest();
                    interest.setName(name);
                    interest = interestRepository.save(interest);
                }
                newInterests.add(interest);
            }
            user.getInterests().clear();
            user.getInterests().addAll(newInterests);
        }

        return userRepository.save(user);
    }

    public Preference getPreferences(Long id) {
        findUser(id);
        return findOrCreatePreference(id);
    }

    @Transactional
    public Preference updatePreferences(Long id, PreferenceDTO dto) {
        findUser(id);
        Preference preference = findOrCreatePreference(id);

        if (dto.getPreferredGender() != null) {
            preference.setPreferredGender(validateGender(dto.getPreferredGender(), true));
        }
        if (dto.getMinAge() != null) {
            preference.setMinAge(dto.getMinAge());
        }
        if (dto.getMaxAge() != null) {
            preference.setMaxAge(dto.getMaxAge());
        }

        if (preference.getMinAge() == null || preference.getMinAge() < MIN_AGE) {
            throw badRequest("Idade mínima da faixa etária: " + MIN_AGE + " anos.");
        }
        if (preference.getMaxAge() == null || preference.getMaxAge() < preference.getMinAge()
                || preference.getMaxAge() > 120) {
            throw badRequest("Faixa etária inválida.");
        }
        return preferenceRepository.save(preference);
    }

    public List<String> listInterests() {
        List<String> names = new ArrayList<>();
        for (Interest interest : interestRepository.findAll()) {
            names.add(interest.getName());
        }
        Collections.sort(names);
        return names;
    }

    // ---------- RF04 - Upload de foto (uma foto principal) ----------

    public User savePhoto(Long id, MultipartFile file) {
        User user = findUser(id);

        if (file == null || file.isEmpty()) {
            throw badRequest("Envie um arquivo de imagem.");
        }

        String original = file.getOriginalFilename();
        if (original == null) {
            original = "";
        }
        original = original.toLowerCase();
        String extension = "";
        if (original.contains(".")) {
            extension = original.substring(original.lastIndexOf('.') + 1);
        }
        String type = file.getContentType();
        if (type == null) {
            type = "";
        }
        List<String> allowed = Arrays.asList("jpg", "jpeg", "png", "webp", "gif");
        if (!allowed.contains(extension) || !type.startsWith("image/")) {
            throw badRequest("Formato inválido. Use jpg, jpeg, png, webp ou gif.");
        }

        String filename = "user-" + id + "-" + UUID.randomUUID() + "." + extension;
        Path folder = Paths.get(uploadDir).toAbsolutePath();
        try {
            Files.createDirectories(folder);
            file.transferTo(folder.resolve(filename).toFile());
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao salvar a foto.");
        }

        deletePhotoFile(user.getPhotoUrl());
        user.setPhotoUrl("/uploads/" + filename);
        return userRepository.save(user);
    }

    public void removePhoto(Long id) {
        User user = findUser(id);
        deletePhotoFile(user.getPhotoUrl());
        user.setPhotoUrl(null);
        userRepository.save(user);
    }

    private void deletePhotoFile(String photoUrl) {
        if (photoUrl != null && photoUrl.startsWith("/uploads/")) {
            try {
                Path folder = Paths.get(uploadDir).toAbsolutePath();
                Files.deleteIfExists(folder.resolve(photoUrl.substring("/uploads/".length())));
            } catch (IOException e) {
                // se não conseguir apagar o arquivo antigo, segue normalmente
            }
        }
    }

    // ---------- Configurações ----------

    public void changePassword(Long id, PasswordDTO dto) {
        User user = findUser(id);
        if (dto.getCurrentPassword() == null || !user.getPassword().equals(dto.getCurrentPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Senha atual incorreta.");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 6) {
            throw badRequest("A nova senha deve ter no mínimo 6 caracteres.");
        }
        user.setPassword(dto.getNewPassword());
        userRepository.save(user);
    }

    @Transactional
    public void deleteAccount(Long id) {
        User user = findUser(id);
        likeRepository.deleteByUserIdOrTargetUserId(id, id);
        matchRepository.deleteByUser1IdOrUser2Id(id, id);
        preferenceRepository.deleteByUserId(id);
        deletePhotoFile(user.getPhotoUrl());
        userRepository.delete(user);
        authService.removeAllFromUser(id);
    }
}

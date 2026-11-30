package com.relacionamento.service;

import com.relacionamento.dto.LikeResultDTO;
import com.relacionamento.dto.MatchDTO;
import com.relacionamento.dto.PublicProfileDTO;
import com.relacionamento.exception.ApiException;
import com.relacionamento.model.Preference;
import com.relacionamento.model.User;
import com.relacionamento.model.UserLike;
import com.relacionamento.model.UserMatch;
import com.relacionamento.repository.LikeRepository;
import com.relacionamento.repository.MatchRepository;
import com.relacionamento.repository.PreferenceRepository;
import com.relacionamento.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SocialService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PreferenceRepository preferenceRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private MatchRepository matchRepository;

    // ---------- RF05 - Descobrir pessoas ----------

    public List<PublicProfileDTO> discover(Long me) {
        String wantedGender = "TODOS";
        int minAge = 18;
        int maxAge = 120;

        Preference preference = preferenceRepository.findByUserId(me);
        if (preference != null) {
            if (preference.getPreferredGender() != null) {
                wantedGender = preference.getPreferredGender();
            }
            if (preference.getMinAge() != null) {
                minAge = preference.getMinAge();
            }
            if (preference.getMaxAge() != null) {
                maxAge = preference.getMaxAge();
            }
        }

        // ids das pessoas que eu já curti ou passei
        Set<Long> evaluated = new HashSet<>();
        for (UserLike like : likeRepository.findByUserId(me)) {
            evaluated.add(like.getTargetUserId());
        }

        List<PublicProfileDTO> result = new ArrayList<>();
        for (User user : userRepository.findAll()) {
            // não mostrar o próprio usuário
            if (user.getId().equals(me)) {
                continue;
            }
            if (!"ACTIVE".equals(user.getStatus())) {
                continue;
            }
            // não mostrar quem já foi avaliado
            if (evaluated.contains(user.getId())) {
                continue;
            }
            // não mostrar quem não corresponde às preferências
            if (!wantedGender.equals("TODOS") && !wantedGender.equals(user.getGender())) {
                continue;
            }
            int age = user.getAge();
            if (age < minAge || age > maxAge) {
                continue;
            }
            result.add(new PublicProfileDTO(user));
        }
        return result;
    }

    // ---------- Curtir ou Passar (e criar o Match) ----------

    @Transactional
    public LikeResultDTO evaluate(Long me, Long targetId, String action) {
        if (targetId.equals(me)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Você não pode avaliar o próprio perfil.");
        }
        User target = userRepository.findById(targetId).orElse(null);
        if (target == null || !"ACTIVE".equals(target.getStatus())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        if (likeRepository.findByUserIdAndTargetUserId(me, targetId) != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Perfil já avaliado.");
        }

        UserLike like = new UserLike();
        like.setUserId(me);
        like.setTargetUserId(targetId);
        like.setAction(action);
        likeRepository.save(like);

        boolean match = false;
        if (action.equals("LIKE")) {
            UserLike reverse = likeRepository.findByUserIdAndTargetUserId(targetId, me);
            if (reverse != null && reverse.getAction().equals("LIKE")) {
                // guarda sempre o menor id em user1 e o maior em user2
                Long user1 = me < targetId ? me : targetId;
                Long user2 = me < targetId ? targetId : me;

                // regra: não criar dois matches entre as mesmas pessoas
                if (!matchRepository.existsByUser1IdAndUser2Id(user1, user2)) {
                    UserMatch newMatch = new UserMatch();
                    newMatch.setUser1Id(user1);
                    newMatch.setUser2Id(user2);
                    matchRepository.save(newMatch);
                }
                match = true;
            }
        }

        PublicProfileDTO matchedUser = null;
        if (match) {
            matchedUser = new PublicProfileDTO(target);
        }
        return new LikeResultDTO(action, match, matchedUser);
    }

    // ---------- Tela de Matches ----------

    public List<MatchDTO> myMatches(Long me) {
        List<MatchDTO> result = new ArrayList<>();
        for (UserMatch match : matchRepository.findByUser1IdOrUser2IdOrderByCreatedAtDesc(me, me)) {
            Long otherId = match.getUser1Id().equals(me) ? match.getUser2Id() : match.getUser1Id();
            User other = userRepository.findById(otherId).orElse(null);
            if (other != null) {
                result.add(new MatchDTO(match.getId(), match.getCreatedAt(), new PublicProfileDTO(other)));
            }
        }
        return result;
    }
}

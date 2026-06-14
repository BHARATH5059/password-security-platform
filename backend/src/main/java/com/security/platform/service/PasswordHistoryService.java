package com.security.platform.service;

import com.security.platform.entity.PasswordHistory;
import com.security.platform.entity.User;
import com.security.platform.repository.PasswordHistoryRepository;
import com.security.platform.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PasswordHistoryService {

    private final PasswordHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordHistoryService(PasswordHistoryRepository historyRepository,
                                   UserRepository userRepository,
                                   PasswordEncoder passwordEncoder) {
        this.historyRepository = historyRepository;
        this.userRepository    = userRepository;
        this.passwordEncoder   = passwordEncoder;
    }

    public boolean isPasswordReused(Long userId, String rawPassword) {
        List<PasswordHistory> history = historyRepository.findLast5ByUserId(userId);
        for (PasswordHistory entry : history) {
            if (passwordEncoder.matches(rawPassword, entry.getPasswordHash())) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public void savePasswordHash(Long userId, String rawPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        String hashed = passwordEncoder.encode(rawPassword);
        PasswordHistory history = PasswordHistory.builder()
            .user(user)
            .passwordHash(hashed)
            .build();
        historyRepository.save(history);
    }

    public int getHistoryCount(Long userId) {
        return historyRepository.findLastNByUserId(userId).size();
    }
}

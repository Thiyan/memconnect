package at.jku.memconnect.auth.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.repository.UserRepository;

/** Creates the admin account on startup when ADMIN_PASSWORD is set and the account doesn't exist yet. */
@Component
public class AdminAccountInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminAccountInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
            @Value("${memconnect.admin.email}") String email,
            @Value("${memconnect.admin.password}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = AuthService.normalize(email);
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(password) || userRepository.existsByEmail(email)) {
            return;
        }
        User admin = new User();
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setDisplayName("MemConnect Admin");
        admin.setRole(Role.ADMIN);
        admin.setTermsAcceptedAt(Instant.now());
        admin.setPrivacyAcceptedAt(Instant.now());
        userRepository.save(admin);
        log.info("Created admin account {}", email);
    }
}

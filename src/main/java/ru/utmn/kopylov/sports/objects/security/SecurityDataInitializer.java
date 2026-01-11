package ru.utmn.kopylov.sports.objects.security;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Profile("JpaEngine")
public class SecurityDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(SecurityDataInitializer.class);

    private final AppUserRepository repository;
    private final BCryptPasswordEncoder encoder;

    public SecurityDataInitializer(AppUserRepository repository, BCryptPasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @PostConstruct
    public void init() {
        if (!repository.existsByUsername("user")) {
            repository.save(new AppUser(
                    "user",
                    encoder.encode("userPass"),
                    Set.of("ROLE_USER")
            ));
            log.info("Создан пользователь (роль user)");
        }

        if (!repository.existsByUsername("admin")) {
            repository.save(new AppUser(
                    "admin",
                    encoder.encode("adminPass"),
                    Set.of("ROLE_ADMIN", "ROLE_USER")
            ));
            log.info("Создан пользователь (роль admin)");
        }
    }
}

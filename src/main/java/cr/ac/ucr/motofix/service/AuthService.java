package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.model.SessionUser;
import cr.ac.ucr.motofix.model.UserAccount;
import cr.ac.ucr.motofix.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<SessionUser> authenticate(
            String email,
            String rawPassword
    ) {
        if (email == null || rawPassword == null) {
            return Optional.empty();
        }

        String cleanEmail = email.trim().toLowerCase();
        String cleanPassword = rawPassword.trim();

        if (cleanEmail.isEmpty() || cleanPassword.isEmpty()) {
            return Optional.empty();
        }

        return userRepository.findByEmail(cleanEmail)
                .filter(UserAccount::isActive)
                .filter(user -> passwordEncoder.matches(
                        cleanPassword,
                        user.getPasswordHash()
                ))
                .map(user -> new SessionUser(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRoleName()
                ));
    }
}

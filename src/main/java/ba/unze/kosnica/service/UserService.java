package ba.unze.kosnica.service;

import ba.unze.kosnica.form.RegisterForm;
import ba.unze.kosnica.model.User;
import ba.unze.kosnica.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StripeService stripeService;

    private static final Logger log = (Logger) LoggerFactory.getLogger(UserService.class);

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, StripeService stripeService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.stripeService = stripeService;
    }

    public User register(RegisterForm form) {
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("Ovaj email je već registrovan");
        }
        User user = new User();
        user.setFullName(form.getFullName());
        user.setEmail(form.getEmail());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user = userRepository.save(user);
        try {
            String customerId = stripeService.createCustomer(user.getEmail(),user.getFullName());
            user.setStripeCustomerId(customerId);
            user = userRepository.save(user);
        } catch(IllegalStateException e) {
            log.error("Nije bilo moguce napraviti Stripe profil za {}: {}", user.getEmail(), e.getMessage());
        }
        return user;
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Korisnik nije pronađen"));
    }
    public User ensureStripeCustomer(User user) {
        if (user.getStripeCustomerId() != null && !user.getStripeCustomerId().isBlank()) {
            return user;
        }
        String customerId = stripeService.createCustomer(user.getEmail(), user.getFullName());
        user.setStripeCustomerId(customerId);
        return userRepository.save(user);
    }
    public void updateFullName(User user, String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Ime i prezime ne smije biti prazno.");
        }
        user.setFullName(fullName.trim());
        userRepository.save(user);
    }

    public void changePassword(User user, String currentPassword, String newPassword) {
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Trenutna lozinka nije ispravna.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Nova lozinka mora imati najmanje 6 znakova.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
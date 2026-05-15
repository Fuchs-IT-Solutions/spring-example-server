package com.fuchsitsolutions.taskmanager.security;

import com.fuchsitsolutions.taskmanager.model.Category;
import com.fuchsitsolutions.taskmanager.model.Task;
import com.fuchsitsolutions.taskmanager.model.User;
import com.fuchsitsolutions.taskmanager.model.enums.RoleName;
import com.fuchsitsolutions.taskmanager.model.enums.TaskStatus;
import com.fuchsitsolutions.taskmanager.repository.CategoryRepository;
import com.fuchsitsolutions.taskmanager.repository.TaskRepository;
import com.fuchsitsolutions.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

/**
 * Initialisiert Demo-Daten beim Start: 4 User mit BCrypt-Hashes, 3 Categories,
 * Tasks pro USER-Owner. Idempotent über {@code existsByUsername}/-name.
 * <p>
 * Im {@code test}-Profil deaktiviert (Tests setzen eigene Fixtures auf).
 * <p>
 * <strong>NICHT FÜR PRODUKTION.</strong> Demo-Passwörter sind absichtlich vorhersagbar
 * — Compliance-Reviewer sehen das im Source und im README sofort.
 * ISO 27001 A.8.33 (Test information protection).
 */
@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("=== Demo Data Initialization (NICHT für Produktion) ===");

        User admin = ensureUser("admin", "admin@example.local", "Admin@2025!", Set.of(RoleName.ADMIN));
        User auditor = ensureUser("auditor", "auditor@example.local", "Auditor@2025!", Set.of(RoleName.AUDITOR));
        User alice = ensureUser("alice", "alice@example.local", "Alice@2025!", Set.of(RoleName.USER));
        User bob = ensureUser("bob", "bob@example.local", "Bob@2025!", Set.of(RoleName.USER));

        Category lernen = ensureCategory("Lernen", "Spring Boot und Java Entwicklung Tutorials");
        Category arbeit = ensureCategory("Arbeit", "Berufliche Aufgaben und Projekte");
        Category persoenlich = ensureCategory("Persönlich", "Persönliche Ziele und Aktivitäten");

        if (taskRepository.count() == 0) {
            seedTask(alice, lernen, "Spring Boot Grundlagen lernen",
                    "REST Controller, Services, Repositories verstehen", TaskStatus.DONE,
                    LocalDate.now().plusDays(-30));
            seedTask(alice, lernen, "JPA und Hibernate Beziehungen",
                    "@OneToMany, @ManyToOne, Lazy Loading", TaskStatus.IN_PROGRESS,
                    LocalDate.now().plusDays(10));
            seedTask(bob, arbeit, "Team-Meeting vorbereiten",
                    "Agenda für Sprint Review", TaskStatus.IN_PROGRESS,
                    LocalDate.now().plusDays(2));
            seedTask(bob, persoenlich, "Joggen gehen",
                    "30 Minuten laufen", TaskStatus.TODO,
                    LocalDate.now().plusDays(1));
            seedTask(admin, arbeit, "Quartals-Compliance-Review",
                    "ISO 27001 Annex A Statuscheck", TaskStatus.TODO,
                    LocalDate.now().plusDays(14));
            log.info("Seeded {} demo tasks", taskRepository.count());
        }

        log.info("Demo users: admin/Admin@2025! · auditor/Auditor@2025! · alice/Alice@2025! · bob/Bob@2025!");
        log.info("=== Demo Data Initialization complete ===");
    }

    private User ensureUser(String username, String email, String rawPassword, Set<RoleName> roles) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User user = User.builder()
                    .username(username)
                    .email(email)
                    .passwordHash(passwordEncoder.encode(rawPassword))
                    .roles(roles)
                    .enabled(true)
                    .locked(false)
                    .failedLoginAttempts(0)
                    .build();
            User saved = userRepository.save(user);
            log.info("Created demo user: {} (roles={})", username, roles);
            return saved;
        });
    }

    private Category ensureCategory(String name, String description) {
        return categoryRepository.findByName(name).orElseGet(() -> {
            Category category = Category.builder()
                    .name(name)
                    .description(description)
                    .build();
            return categoryRepository.save(category);
        });
    }

    private void seedTask(User owner, Category category, String title, String description,
                          TaskStatus status, LocalDate dueDate) {
        Task task = Task.builder()
                .title(title)
                .description(description)
                .status(status)
                .dueDate(dueDate)
                .category(category)
                .owner(owner)
                .build();
        taskRepository.save(task);
    }
}

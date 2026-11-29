package com.campus.erp.auth;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.campus.erp.common.DuplicateResourceException;
import java.util.UUID;
import java.util.List;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserPasswordHistoryRepository passwordHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserPasswordHistoryRepository passwordHistoryRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordHistoryRepository = passwordHistoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public SecurityUser loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return new SecurityUser(user);
    }

    public User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public User findUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public List<User> listUsers() {
        return userRepository.findAll(org.springframework.data.domain.Sort.by("createdAt").descending());
    }

    @org.springframework.transaction.annotation.Transactional
    public User setEnabled(UUID id, boolean enabled) {
        User user = findUserById(id);
        user.setEnabled(enabled);
        return userRepository.save(user);
    }

    @org.springframework.transaction.annotation.Transactional
    public User forcePasswordReset(UUID id, String temporaryPassword) {
        User user = findUserById(id);
        validateNewPassword(user, temporaryPassword);
        rememberCurrentPassword(user);
        String hash = passwordEncoder.encode(temporaryPassword);
        user.setPasswordHash(hash);
        user.setMustChangePassword(true);
        User saved = userRepository.save(user);
        appendPasswordHistory(saved, hash);
        return saved;
    }

    @org.springframework.transaction.annotation.Transactional
    public User changeRole(UUID id, UserRole role) {
        User user = findUserById(id);
        if (role == UserRole.STUDENT && user.getStudentId() == null) {
            throw new IllegalArgumentException("A student account must be linked to a student profile before changing its role");
        }
        if ((role == UserRole.FACULTY || role == UserRole.HOD) && user.getFacultyId() == null) {
            throw new IllegalArgumentException("A faculty or HOD account must be linked to a faculty profile before changing its role");
        }
        if (role != UserRole.STUDENT) user.setStudentId(null);
        if (role != UserRole.FACULTY && role != UserRole.HOD) user.setFacultyId(null);
        user.setRole(role);
        return userRepository.save(user);
    }

    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @org.springframework.transaction.annotation.Transactional
    public User createUser(String username, String email, String rawPassword, UserRole role) {
        return createUser(username, email, rawPassword, role, null, null);
    }

    @org.springframework.transaction.annotation.Transactional
    public User createUser(String username, String email, String rawPassword, UserRole role,
                           UUID studentId, UUID facultyId) {
        return createUser(username, email, rawPassword, role, studentId, facultyId, false);
    }

    @org.springframework.transaction.annotation.Transactional
    public User createUser(String username, String email, String rawPassword, UserRole role,
                           UUID studentId, UUID facultyId, boolean mustChangePassword) {
        if (userRepository.existsByUsername(username) || userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("A user with that username or email already exists");
        }
        String hashedPassword = passwordEncoder.encode(rawPassword);
        User user = new User(username, email, hashedPassword, role);
        user.setStudentId(studentId);
        user.setFacultyId(facultyId);
        user.setMustChangePassword(mustChangePassword);
        User saved = userRepository.save(user);
        appendPasswordHistory(saved, hashedPassword);
        return saved;
    }

    @org.springframework.transaction.annotation.Transactional
    public List<User> createUsersAtomically(List<BulkAccountCreate> accounts) {
        return accounts.stream()
                .map(account -> createUser(account.username(), account.email(), account.temporaryPassword(),
                        account.role(), account.studentId(), account.facultyId(), true))
                .toList();
    }

    @org.springframework.transaction.annotation.Transactional
    public void changePassword(User user, String currentPassword, String newPassword) {
        if (!checkPassword(currentPassword, user.getPasswordHash())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Current password is incorrect");
        }
        validateNewPassword(user, newPassword);
        rememberCurrentPassword(user);
        String hash = passwordEncoder.encode(newPassword);
        user.setPasswordHash(hash);
        user.setMustChangePassword(false);
        User saved = userRepository.save(user);
        appendPasswordHistory(saved, hash);
    }

    private void validateNewPassword(User user, String newPassword) {
        if (newPassword == null || newPassword.length() < 12
                || !newPassword.matches(".*[a-z].*")
                || !newPassword.matches(".*[A-Z].*")
                || !newPassword.matches(".*\\d.*")
                || !newPassword.matches(".*[^A-Za-z0-9].*")) {
            throw new IllegalArgumentException("Password must be at least 12 characters and include uppercase, lowercase, a number, and a symbol");
        }
        if (passwordEncoder.matches(newPassword, user.getPasswordHash())
                || passwordHistoryRepository.findTop5ByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                    .anyMatch(previous -> passwordEncoder.matches(newPassword, previous.getPasswordHash()))) {
            throw new IllegalArgumentException("Choose a password you have not used recently");
        }
    }

    private void appendPasswordHistory(User user, String passwordHash) {
        passwordHistoryRepository.save(new UserPasswordHistory(user.getId(), passwordHash));
        List<UserPasswordHistory> history = passwordHistoryRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        if (history.size() > 5) passwordHistoryRepository.deleteAll(history.subList(5, history.size()));
    }

    private void rememberCurrentPassword(User user) {
        String currentHash = user.getPasswordHash();
        if (!passwordHistoryRepository.existsByUserIdAndPasswordHash(user.getId(), currentHash)) {
            appendPasswordHistory(user, currentHash);
        }
    }

    public record BulkAccountCreate(String username, String email, String temporaryPassword, UserRole role,
                                    UUID studentId, UUID facultyId) { }
}

package com.inventori.fnb.service;

import com.inventori.fnb.entity.Role;
import com.inventori.fnb.entity.User;
import com.inventori.fnb.repository.RoleRepository;
import com.inventori.fnb.repository.SupplierRepository;
import com.inventori.fnb.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class UserAdministrationService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final UserRepository users;
    private final RoleRepository roles;
    private final SupplierRepository suppliers;
    private final PasswordEncoder passwordEncoder;

    public UserAdministrationService(UserRepository users, RoleRepository roles, SupplierRepository suppliers,
                                     PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.suppliers = suppliers;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createUser(String usernameInput, String rawPassword, Long roleId) {
        return createUser(usernameInput, rawPassword, null, roleId, null);
    }

    @Transactional
    public User createUser(String usernameInput, String rawPassword, String email, Long roleId) {
        return createUser(usernameInput, rawPassword, email, roleId, null);
    }

    @Transactional
    public User createSupplierUser(String usernameInput, String rawPassword, Long roleId, Long supplierId) {
        if (supplierId == null) throw new IllegalArgumentException("Akun Supplier harus dihubungkan ke supplier.");
        return createUser(usernameInput, rawPassword, null, roleId, supplierId);
    }

    @Transactional
    public User createSupplierUser(String usernameInput, String rawPassword, String email, Long roleId, Long supplierId) {
        if (supplierId == null) throw new IllegalArgumentException("Akun Supplier harus dihubungkan ke supplier.");
        return createUser(usernameInput, rawPassword, email, roleId, supplierId);
    }

    private User createUser(String usernameInput, String rawPassword, String emailInput, Long roleId, Long supplierId) {
        if (usernameInput == null || usernameInput.isBlank()) {
            throw new IllegalArgumentException("Nama pengguna wajib diisi.");
        }
        String username = usernameInput.trim().toLowerCase(Locale.ROOT);
        if (username.length() < 3 || username.length() > 80 || !username.matches("[a-z0-9._-]+")) {
            throw new IllegalArgumentException("Nama pengguna harus 3–80 karakter dan hanya boleh berisi huruf, angka, titik, garis bawah, atau tanda hubung.");
        }
        if (users.existsByUsername(username)) {
            throw new IllegalArgumentException("Nama pengguna tersebut sudah terdaftar.");
        }
        String email = normalizeEmail(emailInput, false);
        if (email != null && users.findByEmailIgnoreCase(email).isPresent()) {
            throw new IllegalArgumentException("Email tersebut sudah digunakan akun lain.");
        }
        if (rawPassword == null || rawPassword.length() < 8 || rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password harus minimal 8 karakter dan maksimal 72 byte.");
        }
        if (roleId == null) {
            throw new IllegalArgumentException("Pilih role untuk pengguna.");
        }
        Role role = roles.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role yang dipilih tidak ditemukan."));
        boolean supplierRole = role.getName().equals("ROLE_SUPPLIER");
        if (supplierRole != (supplierId != null)) {
            throw new IllegalArgumentException(supplierRole
                    ? "Akun Supplier harus dihubungkan ke supplier."
                    : "Supplier hanya boleh ditautkan ke akun dengan role Supplier.");
        }
        var supplier = supplierRole
                ? suppliers.findById(supplierId).filter(s -> s.isActive())
                    .orElseThrow(() -> new IllegalArgumentException("Supplier aktif tidak ditemukan."))
                : null;
        if (supplier != null && users.existsBySupplier_Id(supplier.getId())) {
            throw new IllegalArgumentException("Supplier tersebut sudah memiliki akun portal.");
        }
        try {
            return users.saveAndFlush(new User(username, passwordEncoder.encode(rawPassword), email, Set.of(role), supplier));
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalArgumentException("Nama pengguna tersebut sudah terdaftar.", exception);
        }
    }

    @Transactional
    public void updateUserEmail(Long userId, String emailInput) {
        User user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Pengguna tidak ditemukan."));
        String email = normalizeEmail(emailInput, true);
        if (users.existsByEmailIgnoreCaseAndIdNot(email, userId)) {
            throw new IllegalArgumentException("Email tersebut sudah digunakan akun lain.");
        }
        user.updateEmail(email);
        users.saveAndFlush(user);
    }

    private String normalizeEmail(String input, boolean required) {
        String email = input == null ? "" : input.trim().toLowerCase(Locale.ROOT);
        if (email.isEmpty() && !required) return null;
        if (email.length() > 160 || !EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Masukkan alamat email yang valid (maksimal 160 karakter).");
        }
        return email;
    }

    @Transactional
    public void deleteUser(Long userId, String currentUsername) {
        User user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Pengguna tidak ditemukan."));
        if (user.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("Akun yang sedang digunakan tidak dapat dihapus.");
        }
        boolean isSuperAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_SUPER_ADMIN"));
        if (isSuperAdmin && users.countByRoleName("ROLE_SUPER_ADMIN") <= 1) {
            throw new IllegalArgumentException("Super Admin terakhir tidak dapat dihapus.");
        }
        users.delete(user);
    }

    @Transactional
    public void changePassword(Long userId, String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 8
                || rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password harus minimal 8 karakter dan maksimal 72 byte.");
        }
        User user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Pengguna tidak ditemukan."));
        user.updatePasswordHash(passwordEncoder.encode(rawPassword));
        users.saveAndFlush(user);
    }
}

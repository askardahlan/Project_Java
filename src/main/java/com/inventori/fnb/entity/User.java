package com.inventori.fnb.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User implements UserDetails {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String username;
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;
    @Column(length = 160, unique = true)
    private String email;
    @Column(nullable = false)
    private boolean enabled = true;
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplier_id", unique = true)
    private Supplier supplier;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    protected User() {}
    public User(String username, String passwordHash, Set<Role> roles) {
        this.username = username; this.passwordHash = passwordHash; this.roles = new HashSet<>(roles);
    }
    public User(String username, String passwordHash, Set<Role> roles, Supplier supplier) {
        this(username, passwordHash, roles);
        this.supplier = supplier;
    }
    public User(String username, String passwordHash, String email, Set<Role> roles, Supplier supplier) {
        this(username, passwordHash, roles, supplier);
        this.email = email;
    }
    public Long getId() { return id; }
    @Override public String getUsername() { return username; }
    @Override public String getPassword() { return passwordHash; }
    public String getEmail() { return email; }
    public Set<Role> getRoles() { return Set.copyOf(roles); }
    public Supplier getSupplier() { return supplier; }
    public void updateEmail(String email) { this.email = email; }
    public void updatePasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return Set.copyOf(roles); }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }
    public void disable() { this.enabled = false; }
}

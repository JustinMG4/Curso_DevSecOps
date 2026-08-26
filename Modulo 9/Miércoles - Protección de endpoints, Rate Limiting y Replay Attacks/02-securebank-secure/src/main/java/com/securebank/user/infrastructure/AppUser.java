package com.securebank.user.infrastructure;

import jakarta.persistence.*;

@Entity
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String passwordHash;
    @Column(nullable = false, length = 300)
    private String scopes;

    protected AppUser() {}
    public AppUser(String username, String passwordHash, String scopes) { this.username = username; this.passwordHash = passwordHash; this.scopes = scopes; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getScopes() { return scopes; }
}

package com.devsecops.apisecuritylab.user;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class LabUser {
    @Id
    private Long id;
    private String username;
    private String passwordHash;
    private String email;
    private String phone;
    private String role;
    private Integer internalRiskScore;
    private String internalNotes;

    protected LabUser() {
    }

    public LabUser(Long id, String username, String passwordHash, String email, String phone, String role, Integer internalRiskScore, String internalNotes) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.internalRiskScore = internalRiskScore;
        this.internalNotes = internalNotes;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public Integer getInternalRiskScore() { return internalRiskScore; }
    public String getInternalNotes() { return internalNotes; }
}

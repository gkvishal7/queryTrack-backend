package com.vishal.queryTrack.security;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.vishal.queryTrack.models.enums.UserRole;

public class UserPrincipal implements UserDetails {

    private final UUID id;
    private final String emailId;
    private final String username;
    private final UserRole role;

    public UserPrincipal(UUID id, String emailId, String username, UserRole role) {
        this.id = id;
        this.emailId = emailId;
        this.username = username;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public String getEmailId() {
        return emailId;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return username == null ? emailId : username;
    }
}

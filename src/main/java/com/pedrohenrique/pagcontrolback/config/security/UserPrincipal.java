package com.pedrohenrique.pagcontrolback.config.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class UserPrincipal implements UserDetails {

    private final UUID id;
    private String username;
    private String password;
    private String name;
    private boolean isEmailVerified;

    public UserPrincipal(UUID id) {
        this.id = id;
    }

    public UserPrincipal(UUID id, String username, String password, String name, boolean isEmailVerified) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.isEmailVerified = isEmailVerified;
    }

    public UUID getId() {
        return this.id;
    }

    public boolean getEmailVerified() {
        return isEmailVerified;
    }

    public String getName() {
        return name;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return this.password;
    }
}

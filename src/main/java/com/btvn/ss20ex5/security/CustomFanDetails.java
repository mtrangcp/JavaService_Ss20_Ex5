package com.btvn.ss20ex5.security;

import com.btvn.ss20ex5.mdel.entity.FanAccount;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomFanDetails implements UserDetails {
    private final FanAccount fanAccount;

    public CustomFanDetails(FanAccount fanAccount) {
        this.fanAccount = fanAccount;
    }

    public FanAccount getFanAccount() { return fanAccount; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority(fanAccount.getRole())); }
    @Override public String getPassword() { return fanAccount.getPassword(); }
    @Override public String getUsername() { return fanAccount.getEmail(); }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
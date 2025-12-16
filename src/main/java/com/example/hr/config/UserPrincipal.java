package com.example.hr.config;

import com.example.hr.users.Role;
import com.example.hr.users.UserEntity;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {
  private final String id;
  private final String username;
  private final String passwordHash;
  private final Role role;
  private final String employeeId;

  public UserPrincipal(UserEntity u) {
    this.id = u.getId();
    this.username = u.getUsername();
    this.passwordHash = u.getPasswordHash();
    this.role = u.getRole();
    this.employeeId = u.getEmployeeId();
  }

  @Override public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
  }
  @Override public String getPassword() { return passwordHash; }
  @Override public String getUsername() { return username; }
  @Override public boolean isAccountNonExpired() { return true; }
  @Override public boolean isAccountNonLocked() { return true; }
  @Override public boolean isCredentialsNonExpired() { return true; }
  @Override public boolean isEnabled() { return true; }
}

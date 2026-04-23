package com.airline.security;

import com.airline.entity.User;
import com.airline.repository.UserRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Not found: " + email));
        return new CustomUserDetails(user);
    }

    public UserDetails loadUserById(Long id) {
        User user = userRepo.findById(id).orElseThrow(() -> new UsernameNotFoundException("Not found: " + id));
        return new CustomUserDetails(user);
    }

    @Getter
    public static class CustomUserDetails implements UserDetails {
        private final Long userId; private final String email;
        private final String password; private final boolean active;
        private final Collection<? extends GrantedAuthority> authorities;

        public CustomUserDetails(User u) {
            this.userId = u.getUserId(); this.email = u.getEmail();
            this.password = u.getPasswordHash(); this.active = u.getIsActive();
            this.authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()));
        }
        @Override public String getUsername() { return email; }
        @Override public boolean isAccountNonExpired() { return true; }
        @Override public boolean isAccountNonLocked() { return active; }
        @Override public boolean isCredentialsNonExpired() { return true; }
        @Override public boolean isEnabled() { return active; }
    }
}

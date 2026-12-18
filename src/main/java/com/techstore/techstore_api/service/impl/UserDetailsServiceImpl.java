package com.techstore.techstore_api.service.impl;

import com.techstore.techstore_api.model.User;
import com.techstore.techstore_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'email: " + email));

        // Sécurité des comptes : un compte désactivé (soft delete) ou bloqué
        // par l'administration ne doit plus pouvoir obtenir de token JWT.
        if (user.isDeleted()) {
            throw new UsernameNotFoundException("Ce compte a été désactivé.");
        }
        if (!user.isVerified()) {
            throw new UsernameNotFoundException("Ce compte est bloqué par l'administration.");
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword() != null ? user.getPassword() : "", // compte invité sans mot de passe => 401 propre
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}
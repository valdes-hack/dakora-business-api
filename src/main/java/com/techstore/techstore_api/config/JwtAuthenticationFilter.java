package com.techstore.techstore_api.config;

import com.techstore.techstore_api.model.User;
import com.techstore.techstore_api.repository.UserRepository;
import com.techstore.techstore_api.service.impl.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final long ACTIVITY_UPDATE_INTERVAL_MS = 5 * 60 * 1000L; // 5 minutes
    private final ConcurrentHashMap<String, Long> lastActivityCache = new ConcurrentHashMap<>();

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = parseJwt(request);
            
            // Si un token valide est présent, on procède à l'authentification
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                String username = jwtUtils.getUserNameFromJwtToken(jwt);

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                // Update last activity timestamp at most once every 5 minutes, asynchronously
                long nowMs = System.currentTimeMillis();
                Long lastUpdate = lastActivityCache.get(username);
                if (lastUpdate == null || (nowMs - lastUpdate) > ACTIVITY_UPDATE_INTERVAL_MS) {
                    lastActivityCache.put(username, nowMs);
                    CompletableFuture.runAsync(() -> {
                        try {
                            User user = userRepository.findByEmail(username).orElse(null);
                            if (user != null) {
                                user.setLastActivityAt(LocalDateTime.now());
                                userRepository.save(user);
                            }
                        } catch (Exception ex) {
                            logger.warn("Failed to update last activity for user: " + username, ex);
                        }
                    });
                }
            }
        } catch (Exception e) {
            logger.error("Impossible de définir l'authentification de l'utilisateur: " + e.getMessage());
        }

        // On passe toujours au filtre suivant, que l'utilisateur soit authentifié ou anonyme
        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }
}
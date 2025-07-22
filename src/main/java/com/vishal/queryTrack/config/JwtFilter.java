package com.vishal.queryTrack.config;

import java.io.IOException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vishal.queryTrack.security.MyUserDetailsService;
import com.vishal.queryTrack.services.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Profile("!test")
public class JwtFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtFilter.class);
    private final JwtService jwtService;
    private final MyUserDetailsService userDetailsService;

    public JwtFilter(JwtService jwtService, MyUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // Handle CORS preflight requests
        if (request.getMethod().equals("OPTIONS")) {
            response.setStatus(HttpServletResponse.SC_OK);
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if(authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            try {
                if (!token.isBlank()) {
                    String emailId = jwtService.extractEmailId(token);
    
                    if (emailId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        try {
                            if (!jwtService.isTokenValid(token)) {
                                sendErrorResponse(response, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
                                logger.warn("Invalid token attempt for user: {}", emailId);
                                return;
                            }

                            UserDetails userDetails = userDetailsService.loadUserByUsername(emailId);
                            
                            UsernamePasswordAuthenticationToken authenticationToken = 
                                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    
                            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
    
                            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                            logger.info("Successfully authenticated user: {} with authorities: {}", emailId, userDetails.getAuthorities());
                        } catch(UsernameNotFoundException ex) {
                            sendErrorResponse(response, "User Not Found", HttpStatus.UNAUTHORIZED);
                            logger.warn("User not found: {}", emailId);
                        }
                    }
                }
            } catch (Exception e) {
                sendErrorResponse(response, "Invalid JWT Token", HttpStatus.UNAUTHORIZED);
                logger.error("Invalid JWT Token: {}", e.getMessage());
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void sendErrorResponse(HttpServletResponse response, String message, HttpStatus status) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonResponse = objectMapper.writeValueAsString(
                Map.of("error", message, "status", status.value())
        );

        response.getWriter().write(jsonResponse);
    }
}

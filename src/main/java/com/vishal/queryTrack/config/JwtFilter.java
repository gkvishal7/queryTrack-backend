package com.vishal.queryTrack.config;

import java.io.IOException;
import java.util.Map;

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
public class JwtFilter extends OncePerRequestFilter {

    private JwtService jwtService;
    private MyUserDetailsService userDetailsService;

    public JwtFilter(JwtService jwtService, MyUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");

        if(authHeader != null && authHeader.startsWith("Bearer "))
        {
            String token = authHeader.substring(7);
            
            try {
                if (!token.isBlank()) {
                    String emailId = jwtService.extractEmailId(token);
    
                    if (emailId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        try{
                            UserDetails userDetails = userDetailsService.loadUserByUsername(emailId);
                            
                            if (jwtService.isTokenValid(token)) {
                                UsernamePasswordAuthenticationToken authenticationToken = 
                                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        
                                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        
                                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                            }
                        }catch(UsernameNotFoundException ex){
                            sendErrorResponse(response, "User Not Found", HttpStatus.UNAUTHORIZED);
                            System.out.println("User Not Found: " + ex.getMessage());
                        }
    
                    }
                }
            } catch (Exception e) {
                sendErrorResponse(response, "Invalid JWT Token", HttpStatus.UNAUTHORIZED);
                System.out.println("Invalid JWT Token: " + e.getMessage()); // Log the error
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

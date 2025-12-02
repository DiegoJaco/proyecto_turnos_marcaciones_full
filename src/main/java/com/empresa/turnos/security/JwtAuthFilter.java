package com.empresa.turnos.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

  private final JwtService jwt;

  public JwtAuthFilter(JwtService jwt) { this.jwt = jwt; }

  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    String auth = req.getHeader("Authorization");
    if (auth != null && auth.startsWith("Bearer ")) {
      try {
        Claims body = jwt.parse(auth.substring(7)).getBody();
        String dni = body.getSubject();
        String rol = String.valueOf(body.get("rol"));
        var token = new UsernamePasswordAuthenticationToken(
            dni, null, List.of(new SimpleGrantedAuthority("ROLE_"+rol)));
        token.setDetails(Map.of("id", body.get("id")));
        SecurityContextHolder.getContext().setAuthentication(token);
      } catch (Exception ignored) { }
    }
    chain.doFilter(req, res);
  }
}


package com.lostfound.system.service;
import com.lostfound.system.dto.*;
import com.lostfound.system.entity.User;
import com.lostfound.system.enums.Role;
import com.lostfound.system.repository.UserRepository;
import com.lostfound.system.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class AuthService {
 private final UserRepository users; private final PasswordEncoder encoder;
 private final AuthenticationManager authManager; private final JwtService jwt;
 public AuthResponse register(RegisterRequest r){
  if(users.existsByEmail(r.email())) throw new IllegalArgumentException("Email is already registered");
  User u=new User(); u.setFullName(r.fullName()); u.setEmail(r.email().toLowerCase()); u.setPassword(encoder.encode(r.password())); u.setRole(Role.USER);
  users.save(u); return response(u);
 }
 public AuthResponse login(LoginRequest r){
  authManager.authenticate(new UsernamePasswordAuthenticationToken(r.email().toLowerCase(),r.password()));
  User u=users.findByEmail(r.email().toLowerCase()).orElseThrow(); return response(u);
 }
 private AuthResponse response(User u){return new AuthResponse(jwt.generateToken(u.getEmail()),"Bearer",u.getEmail(),u.getRole().name());}
}

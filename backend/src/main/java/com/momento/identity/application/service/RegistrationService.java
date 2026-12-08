package com.momento.identity.application.service;

import com.momento.identity.domain.entity.User;
import com.momento.identity.domain.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Locale;

@Service
public class RegistrationService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder){
    this.userRepository = userRepository;;
    this.passwordEncoder = passwordEncoder;
  }
  @Transactional
  public User register(String name, String email, String password){
    if (userRepository.existsByEmailIgnoreCase(email.trim())) {
      throw new IllegalArgumentException("Email already exists");
    }
    User user = new User();
    user.setName(name.trim());
    user.setEmail(email.trim().toLowerCase(Locale.ROOT));
    user.setPasswordHash(passwordEncoder.encode(password));
    user.setEnabled(true);
    return userRepository.save(user);
  }

}

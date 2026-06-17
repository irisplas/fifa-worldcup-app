package com.example.ewdj_project.service;

import com.example.ewdj_project.domein.Role;
import com.example.ewdj_project.domein.User;
import com.example.ewdj_project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Gebruiker niet gevonden: " + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }




    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }




    // registreert nieuwe user
    // Role.USER is default voor gewone gebruikers
    public void registreer(String username, String email, String password) {
        User user = new User(username, email, passwordEncoder.encode(password), Role.USER);
        userRepository.save(user);
    }

    // controleert of een username al bestaat
    public boolean usernameBestaatAl(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    public boolean emailBestaatAl(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
}
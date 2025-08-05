package com.example.clothing.service;

import com.example.clothing.entity.Cart;
import com.example.clothing.entity.Role;
import com.example.clothing.entity.User;
import com.example.clothing.repository.RoleRepository;
import com.example.clothing.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Role role = roleRepository.findByName("ROLE_USER");
        if (role == null) {
            role = new Role();
            role.setName("ROLE_USER");
            role = roleRepository.save(role);
        }
        user.setRoles(Collections.singleton(role));

        // Create and associate a new Cart
        Cart cart = new Cart();
        cart.setUser(user);
        user.setCart(cart);

        return userRepository.save(user);
    }

    @Transactional
    public User createAdminUser(String email, String username, String password) {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN");
        if (adminRole == null) {
            adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            adminRole = roleRepository.save(adminRole);
        }

        User adminUser = userRepository.findByEmail(email).orElse(null);
        if (adminUser == null) {
            adminUser = new User();
            adminUser.setEmail(email);
            adminUser.setUsername(username);
            adminUser.setPassword(passwordEncoder.encode(password));
            adminUser.setRoles(Collections.singleton(adminRole));
            return userRepository.save(adminUser);
        }
        return adminUser;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    // ✅ This method name is now compatible with your CartService call
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}

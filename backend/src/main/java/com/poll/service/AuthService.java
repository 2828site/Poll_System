package com.poll.service;

import com.poll.dto.LoginRequest;
import com.poll.entity.Admin;
import com.poll.repository.AdminRepository;
import com.poll.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.List;

@Service
public class AuthService {

    private final AdminRepository adminRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    public AuthService(AdminRepository adminRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    @Transactional
    public void initAdmin() {
        if (adminRepository.findByUsername(adminUsername).isEmpty()) {
            Admin admin = new Admin();
            admin.setUsername(adminUsername);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Admin.Role.SUPER_ADMIN);
            adminRepository.save(admin);
        }
    }

    public String login(LoginRequest request) {
        Admin admin = adminRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        return jwtUtil.generateToken(admin.getUsername());
    }

    public boolean verifyToken(String token) {
        return jwtUtil.validateToken(token);
    }

    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    public Admin createAdmin(String username, String password, String roleStr) {
        if (adminRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        Admin.Role role = Admin.Role.REGULAR_ADMIN;
        if ("SUPER_ADMIN".equals(roleStr)) {
            role = Admin.Role.SUPER_ADMIN;
        }
        admin.setRole(role);
        return adminRepository.save(admin);
    }

    public void changePassword(Long id, String oldPassword, String newPassword) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        Admin currentAdmin = getCurrentAdmin();
        if (currentAdmin == null) {
            throw new RuntimeException("Not authenticated");
        }

        boolean isSuperAdmin = currentAdmin.getRole() == Admin.Role.SUPER_ADMIN;
        boolean isSelf = currentAdmin.getId().equals(id);

        if (!isSuperAdmin && !isSelf) {
            throw new RuntimeException("Only super admin can change other users' passwords");
        }

        if (!isSuperAdmin) {
            if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
                throw new RuntimeException("Old password is incorrect");
            }
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
    }

    public void deleteAdmin(Long id) {
        long count = adminRepository.count();
        if (count <= 1) {
            throw new RuntimeException("Cannot delete the last admin");
        }
        adminRepository.deleteById(id);
    }

    public Admin getCurrentAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        String username = authentication.getName();
        return adminRepository.findByUsername(username).orElse(null);
    }
}

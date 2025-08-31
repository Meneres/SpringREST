package ru.kata.spring.boot_security.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/")
public class UserController {

    private final UserService userService;
    private final RoleService roleService;

    public UserController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/")
    public String homePage(@AuthenticationPrincipal User user) {
        if (user != null) {
            boolean isAdmin = user.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
            if (isAdmin) {
                return "index-rest";
            } else {
                return "redirect:/user-rest";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/admin")
    public String adminPage(Model model, @AuthenticationPrincipal User currentUser) {
        List<User> users = userService.getAllUsers();
        List<Role> allRoles = roleService.getAllRoles();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", users);
        model.addAttribute("allRoles", allRoles);
        model.addAttribute("newUser", new User());
        return "admin-panel";
    }

    @GetMapping("/admin-rest")
    public String adminRestPage() {
        return "admin-rest";
    }

    // Страница пользователя
    @GetMapping("/user")
    public String userPage(Model model, @AuthenticationPrincipal User user) {
        model.addAttribute("user", user);
        return "user-page";
    }

    @GetMapping("/user-rest")
    public String userRestPage() {
        return "user-rest";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/admin/create")
    public String createUser(@ModelAttribute User user,
                             @RequestParam(value = "selectedRoles", required = false) List<Long> roleIds,
                             Model model,
                             @AuthenticationPrincipal User currentUser) {
        // Валидация ролей
        if (roleIds == null || roleIds.isEmpty()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("allRoles", roleService.getAllRoles());
            model.addAttribute("newUser", user);
            model.addAttribute("errorMessage", "Select at least one role");
            return "admin-panel";
        }

        Set<Role> roles = new HashSet<>();
        for (Long roleId : roleIds) {
            Role role = roleService.getRoleById(roleId);
            if (role != null) {
                roles.add(role);
            }
        }
        user.setRoles(roles);

        try {
            userService.saveUser(user);
            return "redirect:/admin";
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("allRoles", roleService.getAllRoles());
            model.addAttribute("newUser", user);
            model.addAttribute("errorMessage", "User with same username or email already exists");
            return "admin-panel";
        }
    }

    @PostMapping("/admin/update/{id}")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute User user,
                             @RequestParam(value = "selectedRoles", required = false) List<Long> roleIds) {
        user.setId(id);

        if (roleIds != null && !roleIds.isEmpty()) {
            Set<Role> roles = new HashSet<>();
            for (Long roleId : roleIds) {
                Role role = roleService.getRoleById(roleId);
                if (role != null) {
                    roles.add(role);
                }
            }
            user.setRoles(roles);
        }

        userService.updateUser(user);
        return "redirect:/admin";
    }

    @PostMapping("/admin/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin";
    }

    @ModelAttribute("roleNames")
    public List<String> getRoleNames() {
        return roleService.getAllRoles().stream()
                .map(role -> role.getName().replace("ROLE_", ""))
                .collect(Collectors.toList());
    }
}
package ru.kata.spring.boot_security.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class RestUserController {

    private final UserService userService;
    private final RoleService roleService;

    public RestUserController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/current-user")
    public ResponseEntity<User> getCurrentUser(@AuthenticationPrincipal User user) {
        if (user != null) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/roles")
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody User user, 
                                       @RequestParam(value = "roleIds", required = false) List<Long> roleIds) {
        try {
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

            userService.saveUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(user);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            return ResponseEntity.badRequest().body("User with same username or email already exists");
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body("Error creating user: " + ex.getMessage());
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, 
                                       @RequestBody User user,
                                       @RequestParam(value = "roleIds", required = false) List<Long> roleIds) {
        try {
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
            return ResponseEntity.ok(user);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            return ResponseEntity.badRequest().body("User with same username or email already exists");
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body("Error updating user: " + ex.getMessage());
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok().build();
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body("Error deleting user: " + ex.getMessage());
        }
    }
}

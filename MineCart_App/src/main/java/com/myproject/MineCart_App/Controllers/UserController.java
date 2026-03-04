package com.myproject.MineCart_App.Controllers;

import com.myproject.MineCart_App.Entities.Role;
import com.myproject.MineCart_App.Entities.User;
import com.myproject.MineCart_App.Services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserController(UserService userService,
                          PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {

        try {


            user.setPassword(passwordEncoder.encode(user.getPassword()));


            if (user.getRole() == null) {
                user.setRole(Role.CUSTOMER);
            }

            User registeredUser = userService.registerUser(user);

            return ResponseEntity.ok(
                    Map.of(
                            "message", "User Registered Successfully",
                            "user", registeredUser
                    )
            );

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
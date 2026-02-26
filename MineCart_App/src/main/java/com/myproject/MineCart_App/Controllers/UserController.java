package com.myproject.MineCart_App.Controllers;

import com.myproject.MineCart_App.Entities.User;
import com.myproject.MineCart_App.Services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "https://localhost:5174")
@RequestMapping("/api/users")
public class UserController {

    private UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity registerUser(@RequestBody User user) {
        User registeredUser = userService.registerUser(user);
        try {
            return ResponseEntity.ok(Map.of("message", "User Registered Successfully", "user", registeredUser));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

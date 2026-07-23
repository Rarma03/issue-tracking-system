package com.deloitte.userservice.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.userservice.client.IssueFeign;
import com.deloitte.userservice.dto.IssueDto;
import com.deloitte.userservice.dto.LoginDto;
import com.deloitte.userservice.dto.UserDto;
import com.deloitte.userservice.dto.UserEmailIdDto;
import com.deloitte.userservice.exception.AuthenticationFailedException;
import com.deloitte.userservice.exception.UserNotFoundException;
import com.deloitte.userservice.model.User;
import com.deloitte.userservice.service.IUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
// @RestController = @Controller + @ResponseBody
@RequestMapping("/api/users")
@Tag(name = "User", description = "User management APIs")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    IUserService userService;

    @Autowired
    private IssueFeign issueFeign;

    // create a new user
    @Operation(summary = "Create user", description = "Creates a new user account")
    @PostMapping("/create")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserDto userDto) {
        log.info("POST /api/users/create - Creating user with email: {}", userDto.getEmail());
        
        userService.createUser(
            userDto.getEmail(), 
            userDto.getPassword(), 
            userDto.getName(), 
            userDto.getUserDescription(), 
            userDto.getRoleId(),
            userDto.getProfileImage()
        ); 
        
        log.info("User created successfully with email: {}", userDto.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(true);
    }

    // get list for all existing users
    @Operation(summary = "Get all users", description = "Retrieves a list of all registered users")
    @GetMapping("/all-users")
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("GET /api/users/all-users - Fetching all users");
        List<User> users = userService.getAllUsers();
        log.info("Returning {} users", users.size());
        return ResponseEntity.ok(users);
    }

    // login user - auth them
    @Operation(summary = "Login user", description = "Authenticates a user with email and password")
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginDto loginDto) {
        log.info("POST /api/users/login - Login attempt for email: {}", loginDto.getEmail());
        Boolean isAuthenticated = userService.loginUser(loginDto.getEmail(), loginDto.getPassword());

        if (!isAuthenticated) {
            log.warn("Login failed for email: {}", loginDto.getEmail());
            throw new AuthenticationFailedException();
        }

        log.info("Login successful for email: {}", loginDto.getEmail());
        User user = userService.getUserByEmail(loginDto.getEmail())
            .orElseThrow(() -> new UserNotFoundException("User not found with email: " + loginDto.getEmail()));

        return ResponseEntity.ok(user);
    }

    // get user by id
    @Operation(summary = "Get user by ID", description = "Retrieves a user by their unique identifier")
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Long userId) {
        log.info("GET /api/users/{} - Fetching user by ID", userId);

        User user = userService.getUserById(userId)
            .orElseThrow(() -> {
                log.warn("User not found with ID: {}", userId);
                return new UserNotFoundException(userId);
            });

        log.debug("Found user: {}", user.getEmail());
        return ResponseEntity.ok(user);
    }

    @PostMapping("/get-user-id-by-email")
    public ResponseEntity<Long> getUserIdByEmail(@RequestParam String email) {
        log.info("POST /api/users/get-user-id-by-email - Fetching user ID by email: {}", email);
        Long userId = userService.getUserIdByEmail(email);
        return ResponseEntity.ok(userId);
    }

    @Operation(summary = "Search users by email prefix", description = "Returns users whose email starts with the given query (max 10)")
    @GetMapping("/search/email")
    public ResponseEntity<List<UserEmailIdDto>> searchByEmail(
        @RequestParam String query,
        @RequestParam(defaultValue = "10") int limit
    ) {
        log.info("GET /api/users/search/email - Searching users with email prefix: {}", query);
        
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        
        List<UserEmailIdDto> users = userService.searchUsersByEmailPrefix(query.trim(), Math.min(limit, 10));
        log.info("Found {} users matching prefix: {}", users.size(), query);
        return ResponseEntity.ok(users);
    }

    // get issue assigned from user id
    @Operation(summary = "Get issues by user ID", description = "Retrieves all issues assigned to a user")
    @GetMapping("/{userId}/issues")
    public ResponseEntity<?> getIssuesByUserId(@PathVariable Long userId) {
        log.info("GET /api/users/{}/issues - Fetching issues for user", userId);
        // Verify user exists first
        userService.getUserById(userId)
            .orElseThrow(() -> {
                log.warn("User not found with ID: {}", userId);
                return new UserNotFoundException(userId);
            });
            
        ResponseEntity<List<IssueDto>> response = issueFeign.getIssuesByAssigneeId(userId);

        if(response.getBody() == null || response.getBody().isEmpty()) {
            log.info("No issues found for user ID: {}", userId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No issues found for user ID: " + userId);
        }

        log.info("Returning {} issues for user ID: {}", response.getBody() != null ? response.getBody().size() : 0, userId);
        
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    // get issues created by email not username
    @Operation(summary = "Get issues assigned to user by email", description = "Retrieves all issues assigned to a user by their email")
    @GetMapping("/user-email/{email}/issues")
    public ResponseEntity<?> getIssuesByEmail(@PathVariable String email) {
        log.info("GET /api/users/user-email/{}/issues - Fetching issues by email", email);
        Long userId = userService.getUserIdByEmail(email);

        ResponseEntity<List<IssueDto>> response = issueFeign.getIssuesByAssigneeId(userId);

        if(response.getBody() == null || response.getBody().isEmpty()) {
            log.info("No issues found for email: {}", email);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No issues found for email: " + email);
        }

        log.info("Returning {} issues for email: {}", response.getBody() != null ? response.getBody().size() : 0, email);

        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    // get user role by id
    @Operation(summary = "Get user role by ID", description = "Retrieves the role of a user by their unique identifier")
    @GetMapping("/{userId}/role")
    public ResponseEntity<Integer> getUserRoleById(@PathVariable Long userId) {
        log.info("GET /api/users/{}/role - Fetching user role", userId);

        Integer roleId = userService.getUserRoleById(userId);

        log.debug("User {} has role: {}", userId, roleId);
        return ResponseEntity.ok(roleId);
    }

}
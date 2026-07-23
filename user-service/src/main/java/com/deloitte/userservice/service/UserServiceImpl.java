package com.deloitte.userservice.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.deloitte.userservice.dto.UserEmailIdDto;
import com.deloitte.userservice.exception.UserAlreadyExistsException;
import com.deloitte.userservice.exception.UserNotFoundException;
import com.deloitte.userservice.model.User;
import com.deloitte.userservice.repository.UserRepository;
import org.springframework.data.domain.PageRequest;

@Service
public class UserServiceImpl implements IUserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    public void createUser(String email, String password, String name, String userDescription, Integer roleId, String profileImage){
        try {
            log.debug("Creating user with email: {}", email);

            User isUserExist = userRepository.findByEmail(email);
            
            if(isUserExist != null){
                log.warn("User already exists with email: {}", email);
                throw new UserAlreadyExistsException("User with email " + email + " already exists.");
            }

            // Encrypt password before saving
            String encryptedPassword = passwordEncoder.encode(password);
            userRepository.save(new User(roleId, email, encryptedPassword, name, userDescription, profileImage));

            log.info("User created successfully with email: {}", email);
        } catch (UserAlreadyExistsException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while creating user with email: {}", email, e);
            throw new RuntimeException("Failed to create user", e);
        }
    }

    public List<User> getAllUsers(){
        try {
            log.debug("Fetching all users from database");
            List<User> users = userRepository.findAll();
            log.debug("Found {} users", users.size());
            return users;
        } catch (Exception e) {
            log.error("Unexpected error while fetching all users", e);
            throw new RuntimeException("Failed to fetch users", e);
        }
    }

    public Boolean loginUser(String email, String password){
        try {
            log.debug("Authenticating user with email: {}", email);
            User user = userRepository.findByEmail(email);
            
            if (user == null) {
                log.warn("Authentication failed - user not found: {}", email);
                return false;
            }
            
            // Compare encrypted passwords
            if (passwordEncoder.matches(password, user.getPassword())) {
                log.info("Authentication successful for email: {}", email);
                return true;
            } 
            else {
                log.warn("Authentication failed - wrong password for: {}", email);
                return false;
            }
        } catch (Exception e) {
            log.error("Unexpected error during login for email: {}", email, e);
            throw new RuntimeException("Failed to authenticate user", e);
        }
    }

    public Optional<User> getUserById(Long userId){
        try {
            log.debug("Fetching user by ID: {}", userId);
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                log.debug("Found user with ID: {}", userId);
            } else {
                log.debug("No user found with ID: {}", userId);
            }
            return Optional.ofNullable(user);
        } catch (Exception e) {
            log.error("Unexpected error while fetching user by ID: {}", userId, e);
            throw new RuntimeException("Failed to fetch user by ID", e);
        }
    }

    public Long getUserIdByEmail(String email) {
        try {
            log.debug("Fetching user ID by email: {}", email);
            Long userId = userRepository.findIdByEmail(email);

            if(userId == null) {
                log.warn("User not found with email: {}", email);
                throw new UserNotFoundException("User not found with email: " + email);
            }
            
            log.debug("Found user ID: {} for email: {}", userId, email);
            return userId;
        } catch (UserNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while fetching user ID by email: {}", email, e);
            throw new RuntimeException("Failed to fetch user ID by email", e);
        }
    }

    public Optional<User> getUserByEmail(String email) {
        try {
            log.debug("Fetching user by email: {}", email);
            User user = userRepository.findByEmail(email);
            if (user != null) {
                log.debug("Found user with email: {}", email);
            } else {
                log.debug("No user found with email: {}", email);
            }
            return Optional.ofNullable(user);
        } catch (Exception e) {
            log.error("Unexpected error while fetching user by email: {}", email, e);
            throw new RuntimeException("Failed to fetch user by email", e);
        }
    }

    public Integer getUserRoleById(Long userId) {
        try {
            log.debug("Fetching role for user ID: {}", userId);
            Integer roleId = userRepository.findRoleById(userId);

            if(roleId == null) {
                log.warn("User not found with ID: {}", userId);
                throw new UserNotFoundException(userId);
            }

            log.debug("User {} has role: {}", userId, roleId);
            return roleId;
        } catch (UserNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while fetching user role by ID: {}", userId, e);
            throw new RuntimeException("Failed to fetch user role", e);
        }
    }

    // List<IssueDto> getIssuesByUserId(Long userId){}

    // List<IssueDto> getIssuesByUsername(String userName){}

    public List<UserEmailIdDto> searchUsersByEmailPrefix(String prefix, int limit) {
        try {
            log.debug("Searching users by email prefix: {} with limit: {}", prefix, limit);
            List<UserEmailIdDto> users = userRepository.findByEmailStartingWith(prefix, PageRequest.of(0, limit));
            log.debug("Found {} users matching prefix: {}", users.size(), prefix);
            return users;
        } catch (Exception e) {
            log.error("Unexpected error while searching users by email prefix: {}", prefix, e);
            throw new RuntimeException("Failed to search users by email prefix", e);
        }
    }
}

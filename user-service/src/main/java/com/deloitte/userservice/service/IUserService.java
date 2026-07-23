package com.deloitte.userservice.service;

import java.util.List;
import java.util.Optional;

import com.deloitte.userservice.dto.UserEmailIdDto;
import com.deloitte.userservice.model.User;

public interface IUserService {
    void createUser(String email, String password, String name, String userDescription, Integer roleId, String profileImage);

    List<User> getAllUsers();

    Boolean loginUser(String email, String password);

    Optional<User> getUserById(Long userId);

    Long getUserIdByEmail(String email);

    Integer getUserRoleById(Long userId);

    Optional<User> getUserByEmail(String email);

    List<UserEmailIdDto> searchUsersByEmailPrefix(String prefix, int limit);
}
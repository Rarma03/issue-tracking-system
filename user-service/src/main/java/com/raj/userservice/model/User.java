package com.raj.userservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.TableGenerator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Entity
public class User {
    @Column(name = "role_id")
    private Integer roleId;
    // 0 - project owner, 1 - assignee

    @Id
    @TableGenerator(name = "user_gen", initialValue = 100, allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "user_gen")
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "name")
    private String name;

    @Column(name = "user_desc")
    private String userDescription;

    @Column(name = "profile_image", length = 1024)
    private String profileImage;

    public User(Integer roleId, String email, String password, String name, String userDescription,
            String profileImage) {
        this.roleId = roleId;
        this.email = email;
        this.password = password;
        this.name = name;
        this.userDescription = userDescription;
        this.profileImage = profileImage;
    }

}
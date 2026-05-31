package com.deloitte.projectservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Integer roleId;
    private String email;
    private String password;
    private String name;
    private String userDescription;
}

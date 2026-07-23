package com.deloitte.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEmailIdDto {
    private String email;
    private Long userId;
    private String name;
    
}
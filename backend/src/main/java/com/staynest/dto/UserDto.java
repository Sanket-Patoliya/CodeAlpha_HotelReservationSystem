package com.staynest.dto;

import lombok.Builder;
import lombok.Data;
import com.staynest.entity.enums.Role;

@Data
@Builder
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private Role role;
}

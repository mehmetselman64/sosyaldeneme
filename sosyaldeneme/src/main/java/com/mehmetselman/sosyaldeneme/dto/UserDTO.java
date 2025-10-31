package com.mehmetselman.sosyaldeneme.dto;

import com.mehmetselman.sosyaldeneme.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private Role role;
}

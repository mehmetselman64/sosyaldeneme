package com.mehmetselman.sosyaldeneme.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LikeDTO {
    private Long id;
    private UserDTO user;
}

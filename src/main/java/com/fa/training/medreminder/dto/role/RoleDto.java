package com.fa.training.medreminder.dto.role;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleDto {

    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
}

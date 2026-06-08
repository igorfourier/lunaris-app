package com.igor.lunaris.staff.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStaffMemberRequest {
    
    @NotBlank(message = "Name is required")
    @Size(max = 120, message = "Name must not exceed 120 characters")
    private String name;
    
    @Size(max = 180, message = "Email must not exceed 180 characters")
    private String email;
    
    @Size(max = 30, message = "Phone must not exceed 30 characters")
    private String phone;
}

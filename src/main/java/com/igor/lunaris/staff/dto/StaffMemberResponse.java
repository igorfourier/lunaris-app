package com.igor.lunaris.staff.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffMemberResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private boolean active;
}

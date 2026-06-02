package com.igor.lunaris.security;

import com.igor.lunaris.user.Role;

public record CurrentUser(Long id, String email, Role role) {}

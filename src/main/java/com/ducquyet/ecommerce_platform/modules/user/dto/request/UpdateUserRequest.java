package com.ducquyet.ecommerce_platform.modules.user.dto.request;

import com.ducquyet.ecommerce_platform.modules.user.enumeration.Gender;

import java.time.LocalDate;

public record UpdateUserRequest(String fullName, LocalDate birthday, Gender gender, String phoneNumber) {
}

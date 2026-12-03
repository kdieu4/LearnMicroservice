package com.dieuhoang.account_service.domain.dto.response;

import com.dieuhoang.account_service.common.Gender;
import com.dieuhoang.account_service.domain.entity.User;

import java.time.LocalDate;

public record UserResponse(
        Long userId,
        String firstName,
        String lastName,
        Gender gender,
        LocalDate birthday,
        String username,
        String email,
        String phone
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getGender(), user.getBirthday(),
                user.getUsername(), user.getEmail(), user.getPhone());
    }
}

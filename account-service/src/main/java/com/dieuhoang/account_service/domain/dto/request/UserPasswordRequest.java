package com.dieuhoang.account_service.domain.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserPasswordRequest {
    @NotNull(message = "Id must be not null")
    @Min(value = 1, message = "userId must be equals or greater than 1")
    Long id;

    @NotBlank(message = "password must not be blank")
    String password;

    @NotBlank(message = "confirmPassword must not be blank")
    String confirmPassword;
}

package com.dieuhoang.account_service.domain.dto.request;

import com.dieuhoang.account_service.common.Gender;
import com.dieuhoang.account_service.common.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateRequest {
    @NotNull(message = "Id must be not null")
    @Min(value = 1, message = "userId must be equals or greater than 1")
    Long id;

    @NotBlank(message = "firstName must not be blank")
    String firstName;

    @NotBlank(message = "Lastname must not be blank")
    private String lastName;
    private Gender gender;
    private LocalDate birthday;
    private String username;

    @Email(message = "Email invalid")
    private String email;
    private String phone;
    private UserType type;

    private List<AddressRequest> addresses;
}

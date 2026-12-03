package com.dieuhoang.account_service.domain.dto.request;

import com.dieuhoang.account_service.common.Gender;
import com.dieuhoang.account_service.common.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@ToString
public class UserCreationRequest {
    @NotBlank(message = "Firstname must not be blank")
    private String firstName;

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

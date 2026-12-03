package com.dieuhoang.account_service.domain.dto.response;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class UserPageResponse {
    int pageNumber;
    int pageSize;
    long totalPages;
    long totalElements;
    List<UserResponse> users;
}

package com.dieuhoang.account_service.service;


import com.dieuhoang.account_service.domain.dto.request.UserCreationRequest;
import com.dieuhoang.account_service.domain.dto.request.UserPasswordRequest;
import com.dieuhoang.account_service.domain.dto.request.UserUpdateRequest;
import com.dieuhoang.account_service.domain.dto.response.UserPageResponse;
import com.dieuhoang.account_service.domain.dto.response.UserResponse;

public interface UserService {
    UserPageResponse getAllUsers(String keyword, String sort, int page, int size);

    UserResponse getUserDetail(long id);

    long saveUser(UserCreationRequest req);

    void updateUser(UserUpdateRequest req);

    void changPassword(UserPasswordRequest req);

    void deleteUser(long id);
}

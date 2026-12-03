package com.dieuhoang.account_service.service.impl;

import com.dieuhoang.account_service.common.UserStatus;
import com.dieuhoang.account_service.domain.dto.request.UserCreationRequest;
import com.dieuhoang.account_service.domain.dto.request.UserPasswordRequest;
import com.dieuhoang.account_service.domain.dto.request.UserUpdateRequest;
import com.dieuhoang.account_service.domain.dto.response.UserPageResponse;
import com.dieuhoang.account_service.domain.dto.response.UserResponse;
import com.dieuhoang.account_service.domain.entity.Address;
import com.dieuhoang.account_service.domain.entity.User;
import com.dieuhoang.account_service.exception.InvalidDataException;
import com.dieuhoang.account_service.exception.ResourceNotFoundException;
import com.dieuhoang.account_service.repository.AddressRepository;
import com.dieuhoang.account_service.repository.UserRepository;
import com.dieuhoang.account_service.service.UserService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.stream.Collectors.toList;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserServiceImpl implements UserService {
    final UserRepository userRepository;
    final AddressRepository addressRepository;
    final PasswordEncoder passwordEncoder;

    @Override
    public UserPageResponse getAllUsers(String keyword, String sort, int page, int size) {
        log.info("getAllUsers");
        // 1. Sap xep
        Sort.Order order = new Sort.Order(Sort.Direction.ASC, "id");
        if (StringUtils.hasLength(sort)) {
            Pattern pattern = Pattern.compile("(\\w+?)(:)(.+)"); // tencot:asc|desc
            Matcher matcher = pattern.matcher(sort);
            if (matcher.find()) {
                String columnName = matcher.group(1);
                if (matcher.group(3).equalsIgnoreCase("asc")) {
                    order = new Sort.Order(Sort.Direction.ASC, columnName);
                } else {
                    order = new Sort.Order(Sort.Direction.DESC, columnName);
                }
            }

        }
        // 2. Xu ly paging
        int pageNo = 0;
        if (page > 0) {
            pageNo = page - 1;
        }

        Pageable pageable = PageRequest.of(pageNo, size, Sort.by(order));

        Page<User> userPage;
        if (StringUtils.hasLength(keyword)) {
            // search by keyword
            keyword = "%" + keyword.toLowerCase() + "%";
            userPage = userRepository.searchByKeyword(keyword, pageable);

        } else {
            userPage = userRepository.findAll(pageable);
        }

        return getUserPageResponse(page, size, userPage);
    }

    private UserPageResponse getUserPageResponse(int page, int size, Page<User> userPage) {
        log.info("getUserPageResponse");
        List<UserResponse> userList = userPage.stream().map(UserResponse::from).toList();
        return UserPageResponse.builder()
                .pageNumber(page)
                .pageSize(size)
                .totalPages(userPage.getTotalPages())
                .totalElements(userPage.getTotalElements())
                .users(userList)
                .build();
    }

    @Override
    public UserResponse getUserDetail(long id) {
        log.info("getUserDetail");
        User user = getUserById(id);
        return UserResponse.from(user);

    }

    private User getUserById(long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public long saveUser(UserCreationRequest req) {
        log.info("SaveUser");
        // check email
        User userByEmail = userRepository.findByEmail(req.getEmail());
        if (userByEmail != null) {
            throw new InvalidDataException("Email already exists");
        }

        // gan gia tri
        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setBirthday(req.getBirthday());
        user.setGender(req.getGender());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setUsername(req.getUsername());
        user.setType(req.getType());
        user.setStatus(UserStatus.NONE);

        User result = userRepository.save(user);

        Long userId = result.getId();

        if (userId != null) {
            // Luu dia chi
            List<Address> addresses = new ArrayList<>();
            req.getAddresses().forEach(addressRequest -> {
                Address addressEntity = new Address();
                addressEntity.setAddressType(addressEntity.getAddressType());
                addressEntity.setFloor(addressEntity.getFloor());
                addressEntity.setBuilding(addressEntity.getBuilding());
                addressEntity.setStreetNumber(addressEntity.getStreetNumber());
                addressEntity.setStreet(addressEntity.getStreet());
                addressEntity.setCountry(addressEntity.getCountry());
                addressEntity.setCity(addressEntity.getCity());
                addressEntity.setAddressType(addressEntity.getAddressType());
                addressEntity.setUserId(userId);
                addresses.add(addressEntity);
            });
            addressRepository.saveAll(addresses);
        }

        // send email

        return userId;
    }

    @Override
    public void updateUser(UserUpdateRequest req) {
        log.info("Updating user: {}", req);

        User user = getUserById(req.getId());
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setGender(req.getGender());
        user.setBirthday(req.getBirthday());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setUsername(req.getUsername());

        userRepository.save(user);
        log.info("Updated user: {}", user);

        List<Address> addresses = new ArrayList<>();

        req.getAddresses().forEach(addressRequest -> {
            Address addressEntity = new Address();
            addressEntity.setAddressType(addressEntity.getAddressType());
            addressEntity.setFloor(addressEntity.getFloor());
            addressEntity.setBuilding(addressEntity.getBuilding());
            addressEntity.setStreetNumber(addressEntity.getStreetNumber());
            addressEntity.setStreet(addressEntity.getStreet());
            addressEntity.setCountry(addressEntity.getCountry());
            addressEntity.setCity(addressEntity.getCity());
            addressEntity.setAddressType(addressEntity.getAddressType());
            addressEntity.setUserId(user.getId());
            addresses.add(addressEntity);
        });

        addressRepository.saveAll(addresses);
        log.info("Updated addresses: {}", addresses);
    }

    @Override
    public void changPassword(UserPasswordRequest req) {
        log.info("Changing password for user: {}", req);

        // Get user by id
        User user = getUserById(req.getId());
        if (req.getPassword().equals(req.getConfirmPassword())) {
            user.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        userRepository.save(user);
        log.info("Changed password for user: {}", user);
    }

    @Override
    public void deleteUser(long id) {
        log.info("Deleting user: {}", id);

        // Get user by id
        User user = getUserById(id);
        user.setStatus(UserStatus.INACTIVE);

        userRepository.save(user);
        log.info("Deleted user id: {}", id);
    }
}

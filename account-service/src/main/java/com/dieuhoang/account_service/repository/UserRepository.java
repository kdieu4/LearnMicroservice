package com.dieuhoang.account_service.repository;

import com.dieuhoang.account_service.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @Query(value = "select u from User u where u.status='ACTIVE' " +
            "and (lower(u.firstName) like :keyword)" +
            "and (lower(u.lastName) like :keyword)" +
            "and (lower(u.username) like :keyword)" +
            "and (lower(u.phone) like :keyword)" +
            "and (lower(u.email) like :keyword)"
    )
    Page<User> searchByKeyword(String keyword, Pageable pageable);

    User findByEmail(String email);

}

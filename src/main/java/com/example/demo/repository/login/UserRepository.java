package com.example.demo.repository.login;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.User;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

  Boolean existsByUserName(String username);

  Boolean existsByEmail(String email);

  User findAllById(Long id);

  @Query(value = "select userName from users where manufacturing_manager is true", nativeQuery = true)
  List<String> getFactoryManagerName();

  @Query(value = "select count(users) from users where all_auth is true", nativeQuery = true)
  int findRoleAdminCount();

  @Query(value = "select count(users) as admin from users where manufacturing_manager is true or purchasing_manager is true or store_manager is true", nativeQuery = true)
  int findRoleManagerCount();

  User findByUserName(String name);
}

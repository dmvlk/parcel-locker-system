package ru.mirea.postamat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mirea.postamat.backend.entity.UserEntity;

import java.util.List;
import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserEntity, Integer> {
    Optional<UserEntity> findByPhone(String phone);
    boolean existsByPhone(String phone);
    boolean existsByPhoneAndIdNot(String phone, Integer id);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Integer id);
    List<UserEntity> findByPhoneContainingIgnoreCase(String phone);
    List<UserEntity> findByFullNameContainingIgnoreCase(String fullName);
    List<UserEntity> findAllByOrderByFullNameAscIdAsc();
    List<UserEntity> findAllByOrderByPhoneAscIdAsc();
}
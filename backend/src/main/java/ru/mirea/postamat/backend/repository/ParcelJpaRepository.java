package ru.mirea.postamat.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mirea.postamat.backend.entity.ParcelEntity;

import java.util.Optional;

public interface ParcelJpaRepository extends JpaRepository<ParcelEntity, Integer> {
    Optional<ParcelEntity> findByCode(String code);
    boolean existsByCode(String code);
}
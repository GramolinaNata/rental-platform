package com.example.backend.repository;

import com.example.backend.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByApprovedTrue();
    List<Review> findByApprovedFalse();
    List<Review> findByUserId(Long userId);
    List<Review> findByPropertyIdAndApprovedTrue(Long propertyId);

    // Исправленный метод для поиска всех отзывов по propertyId
    @Query("SELECT r FROM Review r WHERE r.property.id = :propertyId")
    List<Review> findByPropertyId(@Param("propertyId") Long propertyId);

    // Удаление отзывов по propertyId с аннотациями
    @Modifying
    @Transactional
    @Query("DELETE FROM Review r WHERE r.property.id = :propertyId")
    void deleteByPropertyId(@Param("propertyId") Long propertyId);
}
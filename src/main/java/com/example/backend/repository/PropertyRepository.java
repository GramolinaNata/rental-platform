package com.example.backend.repository;

import com.example.backend.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByApprovedTrue();

    List<Property> findByApprovedFalse();

    List<Property> findByUserId(Long userId);

    List<Property> findByApprovedTrueAndType(String type);

    List<Property> findByApprovedTrueAndPriceBetween(Double minPrice, Double maxPrice);

    List<Property> findByApprovedTrueAndBedroomsGreaterThanEqual(Integer bedrooms);

    @Query("SELECT p FROM Property p WHERE p.approved = true AND " +
            "(:type IS NULL OR p.type = :type) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
            "(:bedrooms IS NULL OR p.bedrooms >= :bedrooms) AND " +
            "(:location IS NULL OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
            "(:search IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Property> findFilteredProperties(
            @Param("type") String type,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("bedrooms") Integer bedrooms,
            @Param("location") String location,
            @Param("search") String search);

    @Query("SELECT p FROM Property p WHERE p.approved = true AND " +
            "(LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.location) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Property> searchProperties(@Param("query") String query);
}
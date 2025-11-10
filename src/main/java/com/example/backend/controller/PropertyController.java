package com.example.backend.controller;

import com.example.backend.model.Property;
import com.example.backend.repository.PropertyRepository;
import com.example.backend.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/properties")
@CrossOrigin(origins = "http://localhost:3000")
public class PropertyController {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @GetMapping
    public List<Property> getAllProperties() {
        return propertyRepository.findByApprovedTrue();
    }

    @GetMapping("/filter")
    public List<Property> getFilteredProperties(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer bedrooms,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String search) {

        return propertyRepository.findFilteredProperties(type, minPrice, maxPrice, bedrooms, location, search);
    }

    @GetMapping("/search")
    public List<Property> searchProperties(@RequestParam String query) {
        return propertyRepository.searchProperties(query);
    }

    @GetMapping("/type/{type}")
    public List<Property> getPropertiesByType(@PathVariable String type) {
        return propertyRepository.findByApprovedTrueAndType(type);
    }

    @GetMapping("/price-range")
    public List<Property> getPropertiesByPriceRange(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        return propertyRepository.findByApprovedTrueAndPriceBetween(minPrice, maxPrice);
    }

    @GetMapping("/bedrooms/{bedrooms}")
    public List<Property> getPropertiesByBedrooms(@PathVariable Integer bedrooms) {
        return propertyRepository.findByApprovedTrueAndBedroomsGreaterThanEqual(bedrooms);
    }

    @GetMapping("/pending")
    public List<Property> getPendingProperties() {
        return propertyRepository.findByApprovedFalse();
    }

    @GetMapping("/user/{userId}")
    public List<Property> getUserProperties(@PathVariable Long userId) {
        return propertyRepository.findByUserId(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Property> getPropertyById(@PathVariable Long id) {
        Optional<Property> property = propertyRepository.findById(id);
        return property.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Property createProperty(@RequestBody Property property) {
        return propertyRepository.save(property);
    }

    @PutMapping("/{id}/approve")
    public Property approveProperty(@PathVariable Long id) {
        Optional<Property> property = propertyRepository.findById(id);
        if (property.isPresent()) {
            property.get().setApproved(true);
            return propertyRepository.save(property.get());
        }
        return null;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Property> updateProperty(@PathVariable Long id, @RequestBody Property propertyDetails) {
        Optional<Property> property = propertyRepository.findById(id);
        if (property.isPresent()) {
            Property existingProperty = property.get();
            existingProperty.setTitle(propertyDetails.getTitle());
            existingProperty.setDescription(propertyDetails.getDescription());
            existingProperty.setPrice(propertyDetails.getPrice());
            existingProperty.setLocation(propertyDetails.getLocation());
            existingProperty.setType(propertyDetails.getType());
            existingProperty.setBedrooms(propertyDetails.getBedrooms());
            existingProperty.setBathrooms(propertyDetails.getBathrooms());
            existingProperty.setArea(propertyDetails.getArea());

            Property updatedProperty = propertyRepository.save(existingProperty);
            return ResponseEntity.ok(updatedProperty);
        }
        return ResponseEntity.notFound().build();
    }



    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteProperty(@PathVariable Long id) {
        try {
            Optional<Property> propertyOpt = propertyRepository.findById(id);

            if (propertyOpt.isPresent()) {
                // Сначала удаляем все связанные отзывы
                List<com.example.backend.model.Review> reviews = reviewRepository.findByPropertyId(id);
                if (!reviews.isEmpty()) {
                    reviewRepository.deleteAll(reviews);
                }

                // Затем удаляем само объявление
                propertyRepository.deleteById(id);
                return ResponseEntity.ok().build();
            }

            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Ошибка при удалении объявления: " + e.getMessage());
        }
    }
}
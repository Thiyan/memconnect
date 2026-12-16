package at.jku.memconnect.resource.dto;

import at.jku.memconnect.category.dto.CategoryResponse;
import at.jku.memconnect.resource.model.EmergencyLevel;
import at.jku.memconnect.resource.model.Resource;

public record ResourceResponse(Long id, String name, CategoryResponse category, String description, String address,
        String postalCode, String city, String phone, String email, String website, String openingHours,
        boolean emergencyNumber, EmergencyLevel emergencyLevel, int sortOrder) {

    public static ResourceResponse from(Resource r) {
        return new ResourceResponse(r.getId(), r.getName(), CategoryResponse.from(r.getCategory()), r.getDescription(),
                r.getAddress(), r.getPostalCode(), r.getCity(), r.getPhone(), r.getEmail(), r.getWebsite(),
                r.getOpeningHours(), r.isEmergencyNumber(), r.getEmergencyLevel(), r.getSortOrder());
    }
}

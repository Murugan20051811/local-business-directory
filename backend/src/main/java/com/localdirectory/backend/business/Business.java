package com.localdirectory.backend.business;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Document(collection = "businesses")
@CompoundIndex(
        name = "browse_idx",
        def = "{'status': 1, 'active': 1, 'categorySlug': 1, 'averageRating': -1}"
)
public class Business {

    @Version
    private Long version;

    public Long getVersion() { return version; }

    @Id
    private String id;

    @TextIndexed(weight = 3)
    private String name;

    @Indexed
    private String nameLower;

    @TextIndexed
    private String description;

    private String categorySlug;

    @TextIndexed
    private List<String> tags = new ArrayList<>();

    private Address address;

    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint location;

    private String phone;
    private String email;
    private String website;

    /** 1 = budget, 2 = moderate, 3 = premium */
    private int priceRange;

    private List<DayHours> hours = new ArrayList<>();

    private List<BusinessImage> images = new ArrayList<>();

    @Indexed
    private String ownerId;

    private BusinessStatus status = BusinessStatus.PENDING;

    private String rejectionReason;

    private boolean active = true;

    private double averageRating;

    private int reviewCount;

    /** Latest end date among active student offers; null means no student discount. */
    private Instant studentDiscountValidUntil;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    /** The only place a GeoJSON point is built: GeoJsonPoint takes (longitude, latitude). */
    public void setCoordinates(double latitude, double longitude) {
        this.location = new GeoJsonPoint(longitude, latitude);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        this.nameLower = name == null ? null : name.toLowerCase(Locale.ROOT);
    }

    public String getNameLower() { return nameLower; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategorySlug() { return categorySlug; }
    public void setCategorySlug(String categorySlug) { this.categorySlug = categorySlug; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public GeoJsonPoint getLocation() { return location; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public int getPriceRange() { return priceRange; }
    public void setPriceRange(int priceRange) { this.priceRange = priceRange; }

    public List<DayHours> getHours() { return hours; }
    public void setHours(List<DayHours> hours) { this.hours = hours; }

    public List<BusinessImage> getImages() { return images; }
    public void setImages(List<BusinessImage> images) { this.images = images; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public BusinessStatus getStatus() { return status; }
    public void setStatus(BusinessStatus status) { this.status = status; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public Instant getStudentDiscountValidUntil() { return studentDiscountValidUntil; }
    public void setStudentDiscountValidUntil(Instant value) { this.studentDiscountValidUntil = value; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
package com.localdirectory.backend.offer;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "offers")
@CompoundIndex(
        name = "business_live_idx",
        def = "{'businessId': 1, 'active': 1, 'endDate': -1}"
)
public class Offer {

    @Id
    private String id;

    private String businessId;

    private String title;

    private String description;

    /** true = a student discount, which feeds Business.studentDiscountValidUntil. */
    private boolean studentOnly;

    private Instant startDate;

    private Instant endDate;

    private boolean active = true;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    /** An offer is live only if it is active and now is inside its date window. */
    public boolean isLiveAt(Instant now) {
        return active && !now.isBefore(startDate) && now.isBefore(endDate);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isStudentOnly() { return studentOnly; }
    public void setStudentOnly(boolean studentOnly) { this.studentOnly = studentOnly; }

    public Instant getStartDate() { return startDate; }
    public void setStartDate(Instant startDate) { this.startDate = startDate; }

    public Instant getEndDate() { return endDate; }
    public void setEndDate(Instant endDate) { this.endDate = endDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
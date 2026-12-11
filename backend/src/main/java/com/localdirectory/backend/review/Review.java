package com.localdirectory.backend.review;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "reviews")
@CompoundIndexes({
        @CompoundIndex(
                name = "one_review_per_user_idx",
                def = "{'businessId': 1, 'userId': 1}",
                unique = true),
        @CompoundIndex(
                name = "business_recent_idx",
                def = "{'businessId': 1, 'createdAt': -1}")
})
public class Review {

    @Id
    private String id;

    private String businessId;

    private String userId;

    /** Copied from the user at write time, so lists need no extra lookups. */
    private String userName;

    /** 1 to 5, validated in the DTO and again in the service (3.4 and Phase 8). */
    private int rating;

    private String comment;

    /** Set by an admin during moderation. Hidden reviews stay in the database. */
    private boolean hidden;

    private OwnerReply ownerReply;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public boolean isHidden() { return hidden; }
    public void setHidden(boolean hidden) { this.hidden = hidden; }

    public OwnerReply getOwnerReply() { return ownerReply; }
    public void setOwnerReply(OwnerReply ownerReply) { this.ownerReply = ownerReply; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
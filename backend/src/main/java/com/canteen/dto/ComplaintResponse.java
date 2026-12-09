package com.canteen.dto;

import com.canteen.entity.Complaint;
import com.canteen.entity.ComplaintCategory;
import com.canteen.entity.ComplaintStatus;
import java.time.LocalDateTime;

public class ComplaintResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private ComplaintCategory category;
    private String categoryLabel;
    private String description;
    private ComplaintStatus status;
    private String adminResponse;
    private boolean hasPhoto;
    private String photoFileName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ComplaintResponse() {
    }

    public ComplaintResponse(Long id, Long userId, String userName, String userEmail,
                             ComplaintCategory category, String categoryLabel, String description,
                             ComplaintStatus status, String adminResponse, boolean hasPhoto,
                             String photoFileName, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.category = category;
        this.categoryLabel = categoryLabel;
        this.description = description;
        this.status = status;
        this.adminResponse = adminResponse;
        this.hasPhoto = hasPhoto;
        this.photoFileName = photoFileName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ComplaintResponse fromEntity(Complaint complaint) {
        if (complaint == null) return null;
        return new ComplaintResponse(
                complaint.getId(),
                complaint.getUser().getId(),
                complaint.getUser().getName(),
                complaint.getUser().getEmail(),
                complaint.getCategory(),
                complaint.getCategory().getLabel(),
                complaint.getDescription(),
                complaint.getStatus(),
                complaint.getAdminResponse(),
                complaint.getPhotoData() != null && complaint.getPhotoData().length > 0,
                complaint.getPhotoFileName(),
                complaint.getCreatedAt(),
                complaint.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public ComplaintCategory getCategory() {
        return category;
    }

    public void setCategory(ComplaintCategory category) {
        this.category = category;
    }

    public String getCategoryLabel() {
        return categoryLabel;
    }

    public void setCategoryLabel(String categoryLabel) {
        this.categoryLabel = categoryLabel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public String getAdminResponse() {
        return adminResponse;
    }

    public void setAdminResponse(String adminResponse) {
        this.adminResponse = adminResponse;
    }

    public boolean isHasPhoto() {
        return hasPhoto;
    }

    public void setHasPhoto(boolean hasPhoto) {
        this.hasPhoto = hasPhoto;
    }

    public String getPhotoFileName() {
        return photoFileName;
    }

    public void setPhotoFileName(String photoFileName) {
        this.photoFileName = photoFileName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

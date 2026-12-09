package com.canteen.dto;

import com.canteen.entity.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ComplaintUpdateRequest {

    @NotNull(message = "Complaint status is required")
    private ComplaintStatus status;

    @Size(max = 2000, message = "Response must not exceed 2000 characters")
    private String adminResponse;

    public ComplaintUpdateRequest() {
    }

    public ComplaintUpdateRequest(ComplaintStatus status, String adminResponse) {
        this.status = status;
        this.adminResponse = adminResponse;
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
}

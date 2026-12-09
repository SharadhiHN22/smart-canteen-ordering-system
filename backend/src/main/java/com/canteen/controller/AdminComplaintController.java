package com.canteen.controller;

import com.canteen.dto.ApiResponse;
import com.canteen.dto.ComplaintResponse;
import com.canteen.dto.ComplaintUpdateRequest;
import com.canteen.entity.ComplaintStatus;
import com.canteen.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/complaints")
@PreAuthorize("hasRole('ADMIN')")
public class AdminComplaintController {

    private final ComplaintService complaintService;

    public AdminComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getAllComplaints(
            @RequestParam(required = false) ComplaintStatus status) {
        List<ComplaintResponse> complaints = complaintService.getAllComplaintsForAdmin(status);
        return ResponseEntity.ok(ApiResponse.ok("Admin complaints retrieved", complaints));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ComplaintResponse>> updateComplaint(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintUpdateRequest request) {
        ComplaintResponse updated = complaintService.updateComplaintByAdmin(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Complaint updated successfully", updated));
    }
}

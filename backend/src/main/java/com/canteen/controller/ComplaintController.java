package com.canteen.controller;

import com.canteen.dto.ApiResponse;
import com.canteen.dto.ComplaintResponse;
import com.canteen.entity.Complaint;
import com.canteen.entity.ComplaintCategory;
import com.canteen.entity.User;
import com.canteen.service.AuthService;
import com.canteen.service.ComplaintService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final AuthService authService;

    public ComplaintController(ComplaintService complaintService, AuthService authService) {
        this.complaintService = complaintService;
        this.authService = authService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<ComplaintResponse>> submitComplaint(
            @RequestParam("category") ComplaintCategory category,
            @RequestParam("description") String description,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        ComplaintResponse created = complaintService.createComplaint(currentUser, category, description, photo);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Complaint submitted successfully", created));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getMyComplaints() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        List<ComplaintResponse> complaints = complaintService.getMyComplaints(currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Complaints retrieved successfully", complaints));
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getComplaintPhoto(@PathVariable Long id) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        Complaint complaint = complaintService.getComplaintPhotoForUser(id, currentUser);

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (complaint.getPhotoContentType() != null) {
            mediaType = MediaType.parseMediaType(complaint.getPhotoContentType());
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(mediaType)
                .body(complaint.getPhotoData());
    }
}

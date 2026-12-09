package com.canteen.service;

import com.canteen.dto.ComplaintResponse;
import com.canteen.dto.ComplaintUpdateRequest;
import com.canteen.entity.Complaint;
import com.canteen.entity.ComplaintCategory;
import com.canteen.entity.ComplaintStatus;
import com.canteen.entity.Role;
import com.canteen.entity.User;
import com.canteen.exception.BadRequestException;
import com.canteen.exception.ResourceNotFoundException;
import com.canteen.exception.UnauthorizedException;
import com.canteen.repository.ComplaintRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    private static final long MAX_PHOTO_SIZE_BYTES = 2 * 1024 * 1024; // 2 MB
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final ComplaintRepository complaintRepository;

    public ComplaintService(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    @Transactional
    public ComplaintResponse createComplaint(User user,
                                             ComplaintCategory category,
                                             String description,
                                             MultipartFile photo) {
        if (user == null || user.getRole() != Role.STUDENT) {
            throw new UnauthorizedException("Only authenticated students can submit complaints");
        }
        if (category == null) {
            throw new BadRequestException("Complaint category is required");
        }
        if (description == null || description.trim().length() < 5) {
            throw new BadRequestException("Complaint description must be at least 5 characters");
        }
        if (description.trim().length() > 2000) {
            throw new BadRequestException("Complaint description must not exceed 2000 characters");
        }

        Complaint complaint = new Complaint(user, category, description.trim());

        if (photo != null && !photo.isEmpty()) {
            validateAndAttachPhoto(complaint, photo);
        }

        Complaint saved = complaintRepository.save(complaint);
        return ComplaintResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(User user) {
        return complaintRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(ComplaintResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Complaint getComplaintPhotoForUser(Long id, User currentUser) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));

        boolean isOwner = complaint.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not authorized to view this complaint photo");
        }

        if (complaint.getPhotoData() == null || complaint.getPhotoData().length == 0) {
            throw new ResourceNotFoundException("No photo attached to complaint #" + id);
        }

        return complaint;
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAllComplaintsForAdmin(ComplaintStatus statusFilter) {
        List<Complaint> complaints = statusFilter != null
                ? complaintRepository.findByStatusOrderByCreatedAtDesc(statusFilter)
                : complaintRepository.findAllByOrderByCreatedAtDesc();

        return complaints.stream()
                .map(ComplaintResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public ComplaintResponse updateComplaintByAdmin(Long id, ComplaintUpdateRequest request) {
        if (request == null || request.getStatus() == null) {
            throw new BadRequestException("Complaint status is required");
        }

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));

        if (!complaint.getStatus().canTransitionTo(request.getStatus())) {
            throw new BadRequestException("Invalid complaint status transition: Cannot move from '"
                    + complaint.getStatus() + "' to '" + request.getStatus() + "'");
        }

        complaint.setStatus(request.getStatus());
        if (request.getAdminResponse() != null) {
            String trimmed = request.getAdminResponse().trim();
            complaint.setAdminResponse(trimmed.isEmpty() ? null : trimmed);
        }

        Complaint updated = complaintRepository.save(complaint);
        return ComplaintResponse.fromEntity(updated);
    }

    private void validateAndAttachPhoto(Complaint complaint, MultipartFile photo) {
        if (photo.getSize() > MAX_PHOTO_SIZE_BYTES) {
            throw new BadRequestException("Photo size exceeds the 2MB limit");
        }

        String contentType = photo.getContentType() != null ? photo.getContentType().toLowerCase() : "";
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("Only JPEG, PNG, and WebP image files are allowed");
        }

        byte[] bytes;
        try {
            bytes = photo.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Failed to read uploaded photo");
        }

        if (!isValidImageSignature(bytes, contentType)) {
            throw new BadRequestException("Invalid or corrupted image file content");
        }

        String originalName = photo.getOriginalFilename() != null ? StringUtils.cleanPath(photo.getOriginalFilename()) : "photo";
        int lastSlash = Math.max(originalName.lastIndexOf('/'), originalName.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            originalName = originalName.substring(lastSlash + 1);
        }
        if (originalName.length() > 200) {
            originalName = originalName.substring(0, 200);
        }

        complaint.setPhotoData(bytes);
        complaint.setPhotoContentType(contentType);
        complaint.setPhotoFileName(originalName);
    }

    private boolean isValidImageSignature(byte[] bytes, String contentType) {
        if (bytes == null || bytes.length < 12) {
            return false;
        }
        return switch (contentType) {
            case "image/jpeg" -> (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
            case "image/png" -> (bytes[0] & 0xFF) == 0x89
                    && (bytes[1] & 0xFF) == 0x50
                    && (bytes[2] & 0xFF) == 0x4E
                    && (bytes[3] & 0xFF) == 0x47;
            case "image/webp" -> bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                    && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
            default -> false;
        };
    }
}

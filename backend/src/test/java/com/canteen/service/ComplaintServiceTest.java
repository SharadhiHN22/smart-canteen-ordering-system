package com.canteen.service;

import com.canteen.dto.ComplaintResponse;
import com.canteen.dto.ComplaintUpdateRequest;
import com.canteen.entity.Complaint;
import com.canteen.entity.ComplaintCategory;
import com.canteen.entity.ComplaintStatus;
import com.canteen.entity.Role;
import com.canteen.entity.User;
import com.canteen.exception.BadRequestException;
import com.canteen.exception.UnauthorizedException;
import com.canteen.repository.ComplaintRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @InjectMocks
    private ComplaintService complaintService;

    private User studentUser;
    private User otherStudent;
    private User adminUser;

    @BeforeEach
    void setUp() {
        studentUser = new User("Alice", "alice@college.edu", "encoded", Role.STUDENT);
        studentUser.setId(10L);

        otherStudent = new User("Bob", "bob@college.edu", "encoded", Role.STUDENT);
        otherStudent.setId(11L);

        adminUser = new User("Admin", "admin@canteen.com", "encoded", Role.ADMIN);
        adminUser.setId(1L);
    }

    @Test
    @DisplayName("Should allow student to submit complaint with valid category and description")
    void testCreateComplaintSuccess() {
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> {
            Complaint c = invocation.getArgument(0);
            c.setId(50L);
            return c;
        });

        ComplaintResponse res = complaintService.createComplaint(
                studentUser,
                ComplaintCategory.HYGIENE,
                "Tables near the counter need cleaning.",
                null
        );

        assertNotNull(res);
        assertEquals(50L, res.getId());
        assertEquals(ComplaintCategory.HYGIENE, res.getCategory());
        assertEquals("Hygiene", res.getCategoryLabel());
        assertEquals(ComplaintStatus.PENDING, res.getStatus());
        assertFalse(res.isHasPhoto());
    }

    @Test
    @DisplayName("Should accept valid PNG photo upload and attach to complaint")
    void testCreateComplaintWithValidPngPhoto() {
        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        MockMultipartFile validPng = new MockMultipartFile("photo", "issue.png", "image/png", pngBytes);

        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> {
            Complaint c = invocation.getArgument(0);
            c.setId(51L);
            return c;
        });

        ComplaintResponse res = complaintService.createComplaint(
                studentUser,
                ComplaintCategory.FOOD_QUALITY,
                "Food was served cold today.",
                validPng
        );

        assertTrue(res.isHasPhoto());
        assertEquals("issue.png", res.getPhotoFileName());
    }

    @Test
    @DisplayName("Should reject non-image or spoofed photo upload")
    void testCreateComplaintRejectsInvalidPhoto() {
        MockMultipartFile spoofed = new MockMultipartFile(
                "photo", "script.png", "image/png", "not-actually-a-png".getBytes()
        );

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                complaintService.createComplaint(
                        studentUser,
                        ComplaintCategory.OTHER,
                        "Testing invalid image signature.",
                        spoofed
                ));

        assertTrue(ex.getMessage().contains("Invalid or corrupted image"));
        verify(complaintRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject complaint submission by non-student admin account")
    void testAdminCannotSubmitStudentComplaint() {
        assertThrows(UnauthorizedException.class, () ->
                complaintService.createComplaint(
                        adminUser,
                        ComplaintCategory.LATE_SERVICE,
                        "Admins should not submit student complaints.",
                        null
                ));
    }

    @Test
    @DisplayName("Should prevent other students from accessing private complaint photo")
    void testOtherStudentCannotAccessPhoto() {
        Complaint complaint = new Complaint(studentUser, ComplaintCategory.WRONG_ORDER, "Received dosa instead of roll");
        complaint.setId(55L);
        complaint.setPhotoData(new byte[]{1, 2, 3});
        complaint.setPhotoContentType("image/png");

        when(complaintRepository.findById(55L)).thenReturn(Optional.of(complaint));

        assertThrows(UnauthorizedException.class, () -> complaintService.getComplaintPhotoForUser(55L, otherStudent));
        assertDoesNotThrow(() -> complaintService.getComplaintPhotoForUser(55L, adminUser));
    }

    @Test
    @DisplayName("Should allow admin to update complaint status and response, and block backward transition")
    void testAdminUpdateComplaintStatusAndResponse() {
        Complaint complaint = new Complaint(studentUser, ComplaintCategory.FOOD_QUANTITY, "Portion size was very small.");
        complaint.setId(60L);

        when(complaintRepository.findById(60L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ComplaintResponse inProgress = complaintService.updateComplaintByAdmin(
                60L, new ComplaintUpdateRequest(ComplaintStatus.IN_PROGRESS, "Reviewing portion guidelines with kitchen staff.")
        );
        assertEquals(ComplaintStatus.IN_PROGRESS, inProgress.getStatus());
        assertEquals("Reviewing portion guidelines with kitchen staff.", inProgress.getAdminResponse());

        ComplaintResponse resolved = complaintService.updateComplaintByAdmin(
                60L, new ComplaintUpdateRequest(ComplaintStatus.RESOLVED, "Portion size corrected.")
        );
        assertEquals(ComplaintStatus.RESOLVED, resolved.getStatus());

        assertThrows(BadRequestException.class, () ->
                complaintService.updateComplaintByAdmin(60L, new ComplaintUpdateRequest(ComplaintStatus.PENDING, "Reopen"))
        );
    }

    @Test
    @DisplayName("Should retrieve only the logged-in student's complaints")
    void testGetMyComplaints() {
        Complaint c = new Complaint(studentUser, ComplaintCategory.STAFF_BEHAVIOUR, "Rude response at counter 2.");
        c.setId(70L);
        when(complaintRepository.findByUserIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(c));

        List<ComplaintResponse> list = complaintService.getMyComplaints(studentUser);
        assertEquals(1, list.size());
        assertEquals("Staff Behaviour", list.get(0).getCategoryLabel());
    }
}

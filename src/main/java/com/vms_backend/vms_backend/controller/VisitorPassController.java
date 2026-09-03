package com.vms_backend.vms_backend.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vms_backend.vms_backend.dto.VisitorPassResponse;
import com.vms_backend.vms_backend.entity.VisitorMeeting;
import com.vms_backend.vms_backend.entity.Visitors;
import com.vms_backend.vms_backend.repository.VisitorMeetingRepository;
import com.vms_backend.vms_backend.repository.VisitorRepository;
import com.vms_backend.vms_backend.service.EncryptionService;
import com.vms_backend.vms_backend.service.VisitorPassService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/visitor-pass")
@RequiredArgsConstructor
public class VisitorPassController {

    private final VisitorPassService visitorPassService;

    private final VisitorRepository visitorRepository;

    private final EncryptionService encryptionService;
    private final VisitorMeetingRepository visitorMeetingRepository;

    /*  =========================================================
     GET VISITOR PASS
    ========================================================= */

    @GetMapping("/{meetingId}")
    public ResponseEntity<?> getVisitorPass(
            @PathVariable Integer meetingId) {

        try {

            VisitorPassResponse response =
                    visitorPassService.getVisitorPass(
                            meetingId
                    );

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    // =========================================================
    // GET VISITOR PHOTO
    // =========================================================
    //
    // Reads the image bytes directly off disk from whichever path is
    // available, in this priority:
    //   1. VisitorMeeting.photo   (participant-selfie flow, if present)
    //   2. Visitors.photo         (direct visitor-registration flow)
    //
    // This fixes the case where a visitor registered directly (no
    // participant selfie) and VisitorMeeting.photo was always null,
    // causing this endpoint to 404 even though the photo genuinely
    // exists on disk under Visitors.photo.
    //
    // Also normalizes the stored path so it doesn't matter whether it
    // was saved with backslashes, forward slashes, or doubled slashes
    // (e.g. "D:\\uploadings\\x.jpg" or "D://uploadings//x.jpg").

    @GetMapping("/photo/{mobileNo}")
    public ResponseEntity<?> getVisitorPhoto(
            @PathVariable String mobileNo) {

        try {

            String photoPath = null;

            VisitorMeeting meeting =
                    visitorMeetingRepository
                            .findFirstByMobileNoOrderByMeetingIdDesc(mobileNo)
                            .orElse(null);

            if (meeting != null && meeting.getPhoto() != null && !meeting.getPhoto().isBlank()) {
                photoPath = meeting.getPhoto();
            }

            if (photoPath == null) {
                Visitors visitor =
                        visitorRepository.findById(mobileNo).orElse(null);

                if (visitor != null && visitor.getPhoto() != null && !visitor.getPhoto().isBlank()) {
                    photoPath = visitor.getPhoto();
                }
            }

            if (photoPath == null || photoPath.isBlank()) {
                return ResponseEntity.notFound().build();
            }

            // -------------------------------------------------
            // Normalize slashes before resolving on disk
            // -------------------------------------------------

            String normalized = photoPath
                    .replace("\\", "/")
                    .replaceAll("/{2,}", "/");

            Path path = Paths.get(normalized);

            if (!Files.exists(path)) {
                return ResponseEntity.notFound().build();
            }

            byte[] imageBytes = Files.readAllBytes(path);

            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }

            ByteArrayResource resource = new ByteArrayResource(imageBytes);

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + path.getFileName() + "\""
                    )
                    .contentType(MediaType.parseMediaType(contentType))
                    .contentLength(imageBytes.length)
                    .body(resource);

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    "Unable to load visitor photo"
                            )
                    );
        }
    }

    @GetMapping("/decrypt/{token}")
    public ResponseEntity<?> decryptToken(
            @PathVariable String token) {

        try {

            String decrypted =
                    encryptionService.decrypt(token);

            Integer meetingId =
                    Integer.valueOf(decrypted);

            return ResponseEntity.ok(
                    Map.of("meetingId", meetingId)
            );

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                        Map.of(
                            "message",
                            "Invalid visitor pass token"
                        )
                    );
        }
    }
}
//package com.vms_backend.vms_backend.controller;
//
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.Map;
//
//import org.springframework.core.io.ByteArrayResource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.vms_backend.vms_backend.dto.VisitorPassResponse;
//import com.vms_backend.vms_backend.entity.VisitorMeeting;
//import com.vms_backend.vms_backend.repository.VisitorMeetingRepository;
//import com.vms_backend.vms_backend.repository.VisitorRepository;
//import com.vms_backend.vms_backend.service.EncryptionService;
//import com.vms_backend.vms_backend.service.VisitorPassService;
//
//import lombok.RequiredArgsConstructor;
//
//@RestController
//@RequestMapping("/api/visitor-pass")
//@RequiredArgsConstructor
//public class VisitorPassController {
//
//    private final VisitorPassService visitorPassService;
//
//    private final VisitorRepository visitorRepository;
//    
//    private final EncryptionService encryptionService;
//    private final VisitorMeetingRepository visitorMeetingRepository;
//   /*  =========================================================
//     GET VISITOR PASS
//    ========================================================= */
//
//    @GetMapping("/{meetingId}")
//    public ResponseEntity<?> getVisitorPass(
//            @PathVariable Integer meetingId) {
//
//        try {
//
//            VisitorPassResponse response =
//                    visitorPassService.getVisitorPass(
//                            meetingId
//                    );
//
//            return ResponseEntity.ok(response);
//
//        } catch (RuntimeException e) {
//
//            return ResponseEntity
//                    .badRequest()
//                    .body(
//                            Map.of(
//                                    "message",
//                                    e.getMessage()
//                            )
//                    );
//        }
//    }
//    
// // =========================================================
//    // GET VISITOR PHOTO
//    // =========================================================
//
//    @GetMapping("/photo/{mobileNo}")
//    public ResponseEntity<?> getVisitorPhoto(
//            @PathVariable String mobileNo) {
//
//        try {
//        	VisitorMeeting visitor =
//        	        visitorMeetingRepository.findFirstByMobileNoOrderByMeetingIdDesc(mobileNo)
//        	                .orElseThrow(() ->
//        	                        new RuntimeException(
//        	                                "Visitor not found"
//        	                        )
//        	                );
//
//
//        	// -------------------------------------------------
//        	// Photo path stored in database
//        	// -------------------------------------------------
//
//        	String photoPath =
//        	        visitor.getPhoto();
//
////            Visitors visitor =
////                    visitorRepository.findById(mobileNo)
////                            .orElseThrow(() ->
////                                    new RuntimeException(
////                                            "Visitor not found"
////                                    )
////                            );
////
////
////            // -------------------------------------------------
////            // Photo path stored in database
////            // -------------------------------------------------
////
////            String photoPath =
////                    visitor.getPhoto();
//
//
//            if (photoPath == null ||
//                    photoPath.isBlank()) {
//
//                return ResponseEntity
//                        .notFound()
//                        .build();
//            }
//
//
//            // -------------------------------------------------
//            // Read image from backend filesystem
//            // -------------------------------------------------
//
//            Path path =
//                    Paths.get(photoPath);
//
//
//            if (!Files.exists(path)) {
//
//                return ResponseEntity
//                        .notFound()
//                        .build();
//            }
//
//
//            byte[] imageBytes =
//                    Files.readAllBytes(path);
//
//
//            // -------------------------------------------------
//            // Determine image type
//            // -------------------------------------------------
//
//            String contentType =
//                    Files.probeContentType(path);
//
//
//            if (contentType == null) {
//
//                contentType =
//                        MediaType.APPLICATION_OCTET_STREAM_VALUE;
//            }
//
//
//            // -------------------------------------------------
//            // Return image
//            // -------------------------------------------------
//
//            ByteArrayResource resource =
//                    new ByteArrayResource(imageBytes);
//
//
//            return ResponseEntity.ok()
//
//                    .header(
//                            HttpHeaders.CONTENT_DISPOSITION,
//                            "inline; filename=\"" +
//                                    path.getFileName() +
//                                    "\""
//                    )
//
//                    .contentType(
//                            MediaType.parseMediaType(
//                                    contentType
//                            )
//                    )
//
//                    .contentLength(
//                            imageBytes.length
//                    )
//
//                    .body(resource);
//
//
//        } catch (Exception e) {
//
//            return ResponseEntity
//                    .badRequest()
//                    .body(
//                            Map.of(
//                                    "message",
//                                    "Unable to load visitor photo"
//                            )
//                    );
//        }
//    }
//    
//    @GetMapping("/decrypt/{token}")
//    public ResponseEntity<?> decryptToken(
//            @PathVariable String token) {
//
//        try {
//
//            String decrypted =
//                    encryptionService.decrypt(token);
//
//            Integer meetingId =
//                    Integer.valueOf(decrypted);
//
//            return ResponseEntity.ok(
//                    Map.of("meetingId", meetingId)
//            );
//
//        } catch (Exception e) {
//
//            return ResponseEntity
//                    .badRequest()
//                    .body(
//                        Map.of(
//                            "message",
//                            "Invalid visitor pass token"
//                        )
//                    );
//        }
//    }
//}
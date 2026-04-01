package com.project.fcm.identity_service.controllers;

import com.project.fcm.identity_service.dtos.requests.*;
import com.project.fcm.identity_service.dtos.responses.ErrorResponse;
import com.project.fcm.identity_service.dtos.responses.ImportResponse;
import com.project.fcm.identity_service.dtos.responses.UserResponse;
import com.project.fcm.identity_service.services.UserService;
import com.project.fcm.identity_service.utils.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<?> getUser(Authentication auth) {
        try {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(userService.findUserById(UUID.fromString(userId)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PutMapping(value = "/me", consumes = { "multipart/form-data" })
    public ResponseEntity<?> updateMe(Authentication auth, @ModelAttribute UpdateUserRequest request) {
        try {
            String userId = (String) auth.getPrincipal();
            UserResponse updated = userService.updateCurrentUser(UUID.fromString(userId), request);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            return ResponseEntity.ok(userService.searchUsers(keyword, page, size));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }

    }

    @GetMapping("/all")
    public ResponseEntity<?> allUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "student") String type) {
        try {
            return ResponseEntity.ok(userService.findAllUsers(page, size, type));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }

    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(userService.findUserById(id));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/student/{studentId}")
    public ResponseEntity<?> updateStudent(@PathVariable UUID studentId, @RequestBody UpdateUserRequest request) {
        try {
            UserResponse updated = userService.updateStudentUser(studentId, request);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/student")
    public ResponseEntity<?> createStudent(@RequestBody CreateUserRequest request) {
        try {
            UserResponse created = userService.createNewStudent(request);
            return ResponseEntity.ok(created);
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/student/list")
    public ResponseEntity<?> createStudentList(@RequestBody CreateListUserRequest request) {
        try {
            ImportResponse result = userService.createNewStudentList(request.getUsers());
            return ResponseEntity.ok(result);
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(value = "/student/import", consumes = { "multipart/form-data" })
    public ResponseEntity<?> importUsers(@RequestPart("file") MultipartFile file) {
        try {
            ImportResponse result = userService.importStudentsFromExcel(file);
            return ResponseEntity.ok(result);
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/student/export-template")
    public ResponseEntity<?> exportStudentTemplate() {
        try (Workbook workbook = userService.exportStudentTemplate();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            workbook.write(out);

            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=student_template.xlsx");
            headers.set(HttpHeaders.CONTENT_TYPE,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .body(out.toByteArray());

        } catch (IOException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/student/export")
    public ResponseEntity<?> exportStudent() {
        try (Workbook workbook = userService.exportStudents();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            workbook.write(out);

            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=student.xlsx");
            headers.set(HttpHeaders.CONTENT_TYPE,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .body(out.toByteArray());

        } catch (IOException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }

//    @PreAuthorize("hasRole('ADMIN')")
//    @PostMapping("/ban")
//    public ResponseEntity<?> banUser(Authentication auth,
//                                     @RequestBody BanUserRequest request) {
//        try {
//            String userId = (String) auth.getPrincipal();
//            userService.banUser(request, UUID.fromString(userId));
//            return ResponseEntity.ok().build();
//        }  catch (RuntimeException ex) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ErrorResponse(ex.getMessage()));
//        }
//    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @PostMapping("/unban")
//    public ResponseEntity<?> unbanUser(Authentication auth,
//                                       @RequestBody UnbanUserRequest request) {
//        try {
//            String adminId = (String) auth.getPrincipal();
//            userService.unbanUser(request.getUserId(), UUID.fromString(adminId));
//            return ResponseEntity.ok().build();
//        }  catch (RuntimeException ex) {
//            return ResponseEntity
//                    .status(HttpStatus.BAD_REQUEST)
//                    .body(new ErrorResponse(ex.getMessage()));
//        }
//    }

    @GetMapping("/email")
    public ResponseEntity<?> getUserByEmail(@RequestParam String email) {
        try {
            return ResponseEntity.ok(UserMapper.toUser(userService.findUserByEmail(email)));
        } catch (RuntimeException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(ex.getMessage()));
        }
    }
}
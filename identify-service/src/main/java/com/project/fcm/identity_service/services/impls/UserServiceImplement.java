package com.project.fcm.identity_service.services.impls;

import com.project.fcm.identity_service.dtos.requests.BanUserRequest;
import com.project.fcm.identity_service.dtos.requests.CreateUserRequest;
import com.project.fcm.identity_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identity_service.dtos.responses.ImportResponse;
import com.project.fcm.identity_service.dtos.responses.UserResponse;
import com.project.fcm.identity_service.messaging.NotificationSender;
import com.project.fcm.identity_service.models.Role;
import com.project.fcm.identity_service.models.User;
import com.project.fcm.identity_service.models.UserBanRecord;
import com.project.fcm.identity_service.models.enums.Gender;
import com.project.fcm.identity_service.repositories.RoleRepository;
import com.project.fcm.identity_service.repositories.UserBanRecordRepository;
import com.project.fcm.identity_service.repositories.UserRepository;
import com.project.fcm.identity_service.services.CloudinaryService;
import com.project.fcm.identity_service.services.UserService;
import com.project.fcm.identity_service.utils.EmailValidator;
import com.project.fcm.identity_service.utils.ImportExcel;
import com.project.fcm.identity_service.utils.InputValidator;
import com.project.fcm.identity_service.utils.mappers.UserMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;


@Service
@RequiredArgsConstructor
public class UserServiceImplement implements UserService {

    private final UserRepository userRepository;
    private final NotificationSender notificationSender;
    private final RoleRepository roleRepository;
    private final CloudinaryService cloudinaryService;
    private final UserBanRecordRepository banRecordRepository;

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not Found!"));
    }

    @Override
    public UserResponse findUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not Found!"));
        return UserMapper.toUser(user);
    }

    @Override
    public UserResponse updateCurrentUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserMapper.updateFromRequest(user, request);

        if (request.getAvatar() != null && !request.getAvatar().isEmpty()) {
            String oldPublicId = cloudinaryService.extractPublicIdFromUrl(user.getAvatarURL());
            if (oldPublicId != null){
                cloudinaryService.deleteImage(oldPublicId);
            }

            String newAvatarUrl = cloudinaryService.uploadImage(request.getAvatar());
            user.setAvatarURL(newAvatarUrl);
        }

        userRepository.save(user);

        return UserMapper.toUser(user);
    }

    @Override
    public Page<UserResponse> searchUsers(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Role role = roleRepository.findByName("student")
                .orElseThrow(() -> new RuntimeException("Role not found!"));

        Page<User> users = userRepository.findByRole_NameAndNameContainingIgnoreCaseOrRole_NameAndCodeContainingIgnoreCaseOrRole_NameAndEmailContainingIgnoreCase(
                "student", keyword,
                "student", keyword,
                "student", keyword,
                pageable
        );

        List<UserResponse> responseList = users.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(UserMapper::toUser)
                .toList();
        return new PageImpl<>(responseList, pageable, users.getTotalElements());

    }

    @Override
    public Page<UserResponse> findAllUsers(int page, int size, String role) {

        Pageable pageable = PageRequest.of(page, size);

        Role r = roleRepository.findByName(role.toLowerCase())
                .orElseThrow(() -> new RuntimeException("Role not found!"));

        List<User> users = userRepository.findByRole(r);

        List<UserResponse> responseList = users.stream()
                .map(UserMapper::toUser)
                .toList();

        return new PageImpl<>(
                responseList,
                pageable,
                responseList.size()
        );
    }

    @Override
    @Transactional
    public UserResponse updateStudentUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!Objects.equals(user.getRole().getName(), "student")) throw new RuntimeException("You cannot edit this user");

        UserMapper.updateFromRequest(user, request);

        userRepository.save(user);

        System.out.println("================= User Id: " + user.getId());

        notificationSender.sendNotification(
                user.getId(),
                "Your information has been updated by Admin!",
                "http://localhost:666/profile"
        );

        return UserMapper.toUser(user);
    }

    @Override
    @Transactional
    public UserResponse createNewStudent(CreateUserRequest request) {
        if (userRepository.existsByEmailAndName(request.getEmail(), request.getName())
                || userRepository.existsByCodeAndName(request.getCode(), request.getName())){
            throw new RuntimeException("User Already Exist");
        }

        User user = new User();

        if (!EmailValidator.isValid(request.getEmail())) {
            throw new RuntimeException("Invalid email: " + request.getEmail());
        } else {
            user.setEmail(request.getEmail());
        }

        user.setName(request.getName());
        user.setCode(request.getCode());
        user.setMajor(request.getMajor());
        user.setGender(request.getGender());
        if(!InputValidator.isValidBirthday(request.getBirthday())) {
            throw new RuntimeException("Invalid Birthday");
        }
        user.setBirthday(request.getBirthday());
//        user.setNickname(request.getNickname());
//        user.setIntroduction(request.getIntroduction());
//        user.setAvatarURL(request.getAvatarURL());

        Role role = roleRepository.findByName("student")
                .orElseThrow(() -> new RuntimeException("Role not found"));
        user.setRole(role);

        userRepository.save(user);

        return UserMapper.toUser(user);
    }

    @Override
    @Transactional
    public ImportResponse createNewStudentList(List<CreateUserRequest> requests) {
        List<User> users = new ArrayList<>();
        List<String> success = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        Role studentRole = roleRepository.findByName("student")
                .orElseThrow(() -> new RuntimeException("Role not found"));

        for (CreateUserRequest request : requests) {
            // Validate email
            if (!EmailValidator.isValid(request.getEmail())) {
                errors.add("Invalid email: " + request.getEmail());
                continue;
            }

            User user = new User();

            // Check duplicate
            boolean exists = userRepository.existsByEmailAndName(request.getEmail(), request.getName())
                    || userRepository.existsByCodeAndName(request.getCode(), request.getName());
            if (exists) {
                skipped.add("Already exists: " + request.getEmail());
                continue;
            }

            if(request.getEmail() == null || request.getEmail().isEmpty()) {
                errors.add("Email cannot be null");
                continue;
            }

            user.setEmail(request.getEmail());

            if(request.getName() == null || request.getName().isEmpty()) {
                errors.add("Name cannot be null: " + request.getEmail());
                continue;
            }

            user.setName(request.getName());

            if(request.getCode() == null || request.getCode().isEmpty()) {
                errors.add("Code cannot be null: " + request.getEmail());
                continue;
            }

            user.setCode(request.getCode());

            if(request.getMajor() == null || request.getMajor().isEmpty()) {
                errors.add("Major cannot be null: " + request.getEmail());
                continue;
            }

            user.setMajor(request.getMajor());

            if(request.getGender() == null) {
                errors.add("Gender cannot be null: " + request.getEmail());
                continue;
            }

            user.setGender(request.getGender());
            if(!InputValidator.isValidBirthday(request.getBirthday())) {
                errors.add("Invalid Birthday: " + request.getEmail());
                continue;
            }
            user.setBirthday(request.getBirthday());
//            user.setNickname(request.getNickname());
//            user.setIntroduction(request.getIntroduction());
//            user.setAvatarURL(request.getAvatarURL());
            user.setRole(studentRole);

            users.add(user);
            success.add("Imported: " + request.getEmail());
        }

        if (!users.isEmpty()) {
            userRepository.saveAll(users);
        }

        return new ImportResponse(users.size(), success, skipped, errors);
    }

    @Override
    public ImportResponse importStudentsFromExcel(MultipartFile file) {
        List<CreateUserRequest> requests = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String name = ImportExcel.getCellStringValue(row, 0);
                String email = ImportExcel.getCellStringValue(row, 1);
                String code = ImportExcel.getCellStringValue(row, 2);
                String major = ImportExcel.getCellStringValue(row, 3);
                String genderStr = ImportExcel.getCellStringValue(row, 4);
                Gender gender = (genderStr != null) ? Gender.valueOf(genderStr.toUpperCase()) : null;

                LocalDate birthday = null;
                Cell birthdayCell = row.getCell(5);
                if (birthdayCell != null) {
                    CellType cellType = birthdayCell.getCellType();

                    if (cellType == CellType.NUMERIC) {
                        try {
                            birthday = birthdayCell.getLocalDateTimeCellValue().toLocalDate();
                        } catch (IllegalStateException e) {
                            birthday = null;
                        }

                    } else if (cellType == CellType.STRING) {
                        String dateString = birthdayCell.getStringCellValue().trim();

                        if (!dateString.isEmpty()) {
                            try {
                                birthday = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                            } catch (DateTimeParseException e) {
                                birthday = null;
                            }
                        }
                    }
                }

                requests.add(new CreateUserRequest(
                        name,
                        email,
                        code,
                        major,
                        gender,
                        birthday,
                        "student"
                ));
            }

            return createNewStudentList(requests);

        } catch (IOException e) {
            throw new RuntimeException("Failed to read Excel file: " + e.getMessage());
        }
    }

    @Override
    public Workbook exportStudentTemplate() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Template");

        // ===== Header =====
        String[] columns = {"name", "email", "code", "major", "gender", "birthday"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            headerRow.createCell(i).setCellValue(columns[i]);
        }

        // ===== Sample row =====
        Row sampleRow = sheet.createRow(1);
        sampleRow.createCell(0).setCellValue("Nguyen Van A");
        sampleRow.createCell(1).setCellValue("a@example.com");
        sampleRow.createCell(2).setCellValue("STU001");
        sampleRow.createCell(3).setCellValue("IT");
        sampleRow.createCell(4).setCellValue("MALE");

        // Birthday
        DataValidationHelper helper = sheet.getDataValidationHelper();

        CellRangeAddressList birthdayAddress =
                new CellRangeAddressList(1, 1000, 5, 5);

        DataValidationConstraint birthdayConstraint =
                helper.createDateConstraint(
                        DataValidationConstraint.OperatorType.BETWEEN,
                        "01/01/1900",
                        "31/12/2100",
                        "dd/MM/yyyy"
                );

        DataValidation birthdayValidation =
                helper.createValidation(birthdayConstraint, birthdayAddress);

        birthdayValidation.createPromptBox(
                "Birthday format",
                "dd/MM/yyyy"
        );

        birthdayValidation.setShowPromptBox(true);
        birthdayValidation.setShowErrorBox(true);

        sheet.addValidationData(birthdayValidation);

        CreationHelper createHelper = workbook.getCreationHelper();
        CellStyle dateStyle = workbook.createCellStyle();
        dateStyle.setDataFormat(
                createHelper.createDataFormat().getFormat("dd/MM/yyyy")
        );

        // sample birthday
        Cell birthdayCell = sampleRow.createCell(5);
        birthdayCell.setCellStyle(dateStyle);
        birthdayCell.setCellValue(
                java.sql.Date.valueOf(LocalDate.of(2000, 1, 1))
        );


        // ===== Dropdown: MAJOR =====
        String[] majors = {
                "Software Engineering",
                "Information Assurance",
                "Artificial Intelligence",
                "Information Systems",
                "Digital Marketing",
                "Business Administration",
                "Graphic Design",
                "Multimedia Communications"
        };

        Sheet majorSheet = workbook.createSheet("Majors");
        for (int i = 0; i < majors.length; i++) {
            majorSheet.createRow(i).createCell(0).setCellValue(majors[i]);
        }
        workbook.setSheetHidden(workbook.getSheetIndex(majorSheet), true);

        Name majorRange = workbook.createName();
        majorRange.setNameName("MAJOR_LIST");
        majorRange.setRefersToFormula("Majors!$A$1:$A$" + majors.length);

        CellRangeAddressList majorAddress =
                new CellRangeAddressList(1, 1000, 3, 3);

        DataValidationConstraint majorConstraint =
                helper.createFormulaListConstraint("MAJOR_LIST");

        sheet.addValidationData(
                helper.createValidation(majorConstraint, majorAddress)
        );

        // ===== Dropdown: GENDER =====
        String[] genders = {"MALE", "FEMALE", "OTHER"};
        CellRangeAddressList genderAddress =
                new CellRangeAddressList(1, 1000, 4, 4);

        DataValidationConstraint genderConstraint =
                helper.createExplicitListConstraint(genders);

        sheet.addValidationData(
                helper.createValidation(genderConstraint, genderAddress)
        );

        // ===== Freeze header =====
        sheet.createFreezePane(0, 1);

        // ===== Auto size =====
        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        return workbook;
    }

    @Override
    public Workbook exportStudents() {

        Role role = roleRepository.findByName("student")
                .orElseThrow(() -> new RuntimeException("Role student not found"));

        List<User> students = userRepository.findByRole(role);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Students");

        String[] columns = {"name", "mail", "code", "major", "GENDER", "birthday"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            headerRow.createCell(i).setCellValue(columns[i]);
        }

        CreationHelper createHelper = workbook.getCreationHelper();
        CellStyle dateStyle = workbook.createCellStyle();
        dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd/MM/yyyy"));

        int rowIdx = 1;
        for (User student : students) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(student.getName());
            row.createCell(1).setCellValue(student.getEmail());
            row.createCell(2).setCellValue(student.getCode());
            row.createCell(3).setCellValue(student.getMajor());
            row.createCell(4).setCellValue(
                    student.getGender() != null ? student.getGender().toString() : "UNKNOWN"
            );
            if (student.getBirthday() != null) {
                Cell birthdayCell = row.createCell(5);
                birthdayCell.setCellStyle(dateStyle);
                birthdayCell.setCellValue(java.sql.Date.valueOf(student.getBirthday()));
            }
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        return workbook;
    }

    @Override
    @Transactional
    public void banUser(BanUserRequest request, UUID userId) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        User admin = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if(!user.getRole().getName().equals("student")) {
            throw new RuntimeException("You cannot ban this user");
        }

        Optional<UserBanRecord> activeBan = banRecordRepository
                .findFirstByUserIdAndBannedUntilAfterOrderByBannedUntilDesc(
                        userId, LocalDateTime.now()
                );

        if (activeBan.isPresent()) {
            throw new RuntimeException("User is already banned until " + activeBan.get().getBannedUntil());
        }

        List<UserBanRecord> history = banRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);

        int violationCount = history.size() + 1;

        LocalDateTime bannedUntil = LocalDateTime.now().plus(getBanDuration(violationCount));

        UserBanRecord record = new UserBanRecord();
        record.setUser(user);
        record.setBannedBy(admin);
        record.setReason(request.getReason());
        record.setBannedUntil(bannedUntil);

        banRecordRepository.save(record);

        notificationSender.sendNotification(
                user.getId(),
                "Your account has been banned by Admin!",
                ""
        );
    }

    @Override
    public void unbanUser(UUID userId, UUID adminId) {
        Optional<UserBanRecord> activeBan =
                banRecordRepository.findFirstByUserIdAndBannedUntilAfterOrderByBannedUntilDesc(
                        userId, LocalDateTime.now()
                );

        if (activeBan.isEmpty()) {
            return;
        }

        UserBanRecord record = activeBan.get();
        record.setBannedUntil(LocalDateTime.now());
        record.setReason(record.getReason() + " | Unbanned manually");

        banRecordRepository.save(record);
    }

    private Duration getBanDuration(int violationCount) {
        return switch (violationCount) {
            case 1 -> Duration.ofDays(1);   // lần 1
            case 2 -> Duration.ofDays(3);   // lần 2
            case 3 -> Duration.ofDays(7);   // lần 3
            default -> Duration.ofDays(30); // lần 4+
        };
    }
}

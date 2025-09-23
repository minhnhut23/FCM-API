package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.models.CreateClubForm;
import com.project.fcm.club_service.models.FileAttachment;
import com.project.fcm.club_service.models.User;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import com.project.fcm.club_service.repositories.CreateClubRepository;
import com.project.fcm.club_service.repositories.FileAttachmentRepository;
import com.project.fcm.club_service.repositories.UserRepository;
import com.project.fcm.club_service.services.CreateClubService;
import com.project.fcm.club_service.utils.mappers.CreateClubMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class CreateClubServiceImplement implements CreateClubService {

    private final CreateClubRepository createClubFormRepository;
    private final UserRepository userRepository;
    private final FileAttachmentRepository fileAttachmentRepository;

    @Override
    public CreateClubResponse createClub(CreateClubRequest request) {
        if (createClubFormRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Club name already exists");
        }

        User founder = userRepository.findById(request.getFounderId())
                .orElseThrow(() -> new IllegalArgumentException("Founder not found"));

        CreateClubForm clubForm = CreateClubForm.builder()
                .name(request.getName())
                .introduction(request.getIntroduction())
                .status(CreateClubStatus.PENDING)
                .founder(founder)
                .build();

        if (request.getFiles() != null && !request.getFiles().isEmpty()) {
            List<FileAttachment> attachments = request.getFiles().stream().map(file -> {
                String filePath = saveFile(file, clubForm.getId() != null ? clubForm.getId() : UUID.randomUUID());
                return FileAttachment.builder()
                        .fileName(file.getOriginalFilename())
                        .filePath(filePath)
                        .clubForm(clubForm)
                        .build();
            }).toList();

            clubForm.getFileAttachments().addAll(attachments);
        }

        createClubFormRepository.save(clubForm);

        return CreateClubMapper.toResponse(clubForm);
    }

    private String saveFile(MultipartFile file, UUID clubId) {
        try {
            String uploadDir = "uploads/clubs/" + clubId;
            File dir = new File(uploadDir);
            if (!dir.exists())
                dir.mkdirs();

            String filePath = uploadDir + "/" + file.getOriginalFilename();
            file.transferTo(new File(filePath));

            return filePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + file.getOriginalFilename(), e);
        }
    }

    @Override
    public CreateClubResponse getProposalById(UUID id) {
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));
        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public List<CreateClubResponse> getAllProposals() {
        return createClubFormRepository.findAll().stream()
                .map(proposal -> CreateClubMapper.toResponse(proposal))
                .collect(Collectors.toList());
    }

    @Override
    public CreateClubResponse approveProposal(UUID id) {
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.TRIAL);
        createClubFormRepository.save(proposal);

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public CreateClubResponse rejectProposal(UUID id) {
        CreateClubForm proposal = createClubFormRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

        proposal.setStatus(CreateClubStatus.REJECTED);
        createClubFormRepository.save(proposal);

        return CreateClubMapper.toResponse(proposal);
    }

    @Override
    public void cancelProposal(UUID id) {
        if (!createClubFormRepository.existsById(id)) {
            throw new IllegalArgumentException("Proposal not found");
        }
        createClubFormRepository.deleteById(id);
    }
}

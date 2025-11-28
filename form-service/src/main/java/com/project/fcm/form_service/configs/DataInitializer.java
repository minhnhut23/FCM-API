package com.project.fcm.form_service.configs;

import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.FormQuestion;
import com.project.fcm.form_service.models.enums.FormStatus;
import com.project.fcm.form_service.repositories.FormRepository;
import com.project.fcm.form_service.repositories.FormQuestionRepository;
import com.project.fcm.form_service.seed.FormData;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    CommandLineRunner initForms(FormRepository formRepository,
            FormQuestionRepository questionRepository) {
        return args -> seedForms(formRepository, questionRepository);
    }

    @Transactional
    public void seedForms(FormRepository formRepository,
            FormQuestionRepository questionRepository) {

        System.out.println("=== INIT SAMPLE FORMS ===");

        FormData.sampleForms().forEach(sample -> {

            if (formRepository.existsByTitle(sample.getTitle())) {
                System.out.println("Form existed: " + sample.getTitle());
                return;
            }

            // Create form
            Form form = Form.builder()
                    .title(sample.getTitle())
                    .description(sample.getDescription())
                    .createdBy(null) // admin system seed
                    .clubId(null) // có thể update sau nếu cần gắn club
                    .status(FormStatus.PUBLISHED)
                    .type(sample.getType()) // <-- type lấy từ mẫu
                    .build();

            // Build questions
            sample.getQuestions().forEach(q -> {
                FormQuestion fq = FormQuestion.builder()
                        .form(form)
                        .question(q.getQuestion())
                        .type(q.getType())
                        .options(q.getOptions())
                        .orderIndex(q.getOrderIndex())
                        .build();

                // Quan trọng: add vào list để JPA quản lý đúng quan hệ
                form.getQuestions().add(fq);
            });

            // save form => cascade ALL => tự save questions
            formRepository.save(form);

            System.out.println("✔ Created form: " + sample.getTitle() +
                    " | Type: " + sample.getType());
        });

        System.out.println("=== SAMPLE FORM INIT DONE ===");
    }
}

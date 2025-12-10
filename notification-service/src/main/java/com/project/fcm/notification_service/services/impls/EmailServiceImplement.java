package com.project.fcm.notification_service.services.impls;

import com.project.fcm.notification_service.clients.UserClient;
import com.project.fcm.notification_service.dtos.response.UserResponse;
import com.project.fcm.notification_service.messaging.EmailMessage;
import com.project.fcm.notification_service.services.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailServiceImplement implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    private static final String DEFAULT_RECEIVER = "minhnhut23.work@gmail.com";
    private final UserClient userClient;

    public void sendEmailFromTemplate(EmailMessage message) {
        try {
            UserResponse user = userClient.getUserById(message.getUserId());

            Map<String, Object> vars = new HashMap<>(message.getVariables());
            vars.put("userName", user.getName());
            vars.put("code", user.getCode());
            vars.put("schoolYear", Calendar.getInstance().get(Calendar.YEAR));
            vars.put("confirmationLink", "localhost:666");

            Context context = new Context();
            context.setVariables(vars);
            String htmlContent = templateEngine.process("email/" + message.getTemplateName(), context);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            helper.setTo(DEFAULT_RECEIVER);
            helper.setCc(user.getEmail());
            helper.setSubject(message.getSubject());
            helper.setText(htmlContent, true);
            helper.setFrom("noreply@fcm.edu.vn");

            mailSender.send(mimeMessage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

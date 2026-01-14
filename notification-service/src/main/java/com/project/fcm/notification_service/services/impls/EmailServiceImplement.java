package com.project.fcm.notification_service.services.impls;

import com.project.fcm.notification_service.clients.ClubClient;
import com.project.fcm.notification_service.clients.UserClient;
import com.project.fcm.notification_service.dtos.OtpCache;
import com.project.fcm.notification_service.dtos.responses.ClubResponse;
import com.project.fcm.notification_service.dtos.responses.UserResponse;
import com.project.fcm.notification_service.messaging.EmailMessage;
import com.project.fcm.notification_service.services.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.project.fcm.notification_service.utils.OtpUtil.generateOtp;

@Service
@RequiredArgsConstructor
public class EmailServiceImplement implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    private static final String DEFAULT_RECEIVER = "minhnhut23.work@gmail.com";
    private final UserClient userClient;
    private final ClubClient clubClient;

    public void sendEmailFromTemplate(EmailMessage message) {
        try {
            UserResponse user = userClient.getUserById(message.getUserId());


            Map<String, Object> vars = new HashMap<>(message.getVariables());
            vars.put("userName", user.getName());
            if (message.getClubId() != null) {
                ClubResponse club = clubClient.getClubDetail(message.getClubId());
                vars.put("clubName", club.getName());
            }
            vars.put("code", user.getCode());
            vars.put("schoolYear", Calendar.getInstance().get(Calendar.YEAR));
            vars.put("confirmationLink", "http://localhost:666");

            Context context = new Context();
            context.setVariables(vars);
            String htmlContent = templateEngine.process("email/" + message.getTemplateName(), context);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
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

    private void sendOtpEmail(UUID userId, String otp) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("otp", otp);

        EmailMessage message = new EmailMessage(
                userId,
                null,
                "OTP Verification Code",
                "otp-verification",
                vars
        );

        sendEmailFromTemplate(message);
    }

    @Override
    public void sendOtp(UUID userId) {
        String key = "otp:user:" + userId;

        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            throw new RuntimeException("OTP already sent");
        }

        String otp = generateOtp();

        redisTemplate.opsForValue().set(
                key,
                new OtpCache(passwordEncoder.encode(otp), 0),
                5,
                TimeUnit.MINUTES
        );

       sendOtpEmail(userId, otp);
    }

    @Override
    public void verifyOtp(UUID userId, String inputOtp) {
        String key = "otp:user:" + userId;

        OtpCache cache = (OtpCache) redisTemplate.opsForValue().get(key);

        if (cache == null) {
            throw new RuntimeException("OTP expired");
        }

        if (!passwordEncoder.matches(inputOtp, cache.getHash())) {
            throw new RuntimeException("Invalid OTP");
        }

        redisTemplate.delete(key);
    }


}

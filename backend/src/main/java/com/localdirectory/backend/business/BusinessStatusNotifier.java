package com.localdirectory.backend.business;

import com.localdirectory.backend.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class BusinessStatusNotifier {

    private static final Logger log = LoggerFactory.getLogger(BusinessStatusNotifier.class);

    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final boolean enabled;

    public BusinessStatusNotifier(UserRepository userRepository, JavaMailSender mailSender,
                                  @Value("${app.mail.enabled:false}") boolean enabled) {
        this.userRepository = userRepository;
        this.mailSender = mailSender;
        this.enabled = enabled;
    }

    @Async
    public void notifyStatus(String ownerId, String businessName, BusinessStatus status, String reason) {
        if (!enabled) return;
        var owner = userRepository.findById(ownerId);
        if (owner.isEmpty()) {
            log.warn("Cannot notify about business {}: owner {} was not found", businessName, ownerId);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(owner.get().getEmail());
        message.setSubject("Business listing status updated: " + businessName);
        message.setText(switch (status) {
            case APPROVED -> "Your business listing \"" + businessName + "\" has been approved.";
            case REJECTED -> "Your business listing \"" + businessName + "\" was rejected.\nReason: " + reason;
            case SUSPENDED -> "Your business listing \"" + businessName + "\" was suspended.\nReason: " + reason;
            case PENDING -> throw new IllegalArgumentException("Pending status does not trigger an email");
        });

        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.warn("Email notification failed for business status update: {}", businessName, e);
        }
    }
}

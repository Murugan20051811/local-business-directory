package com.localdirectory.backend.business;

import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BusinessStatusNotifierTest {

    @Test
    void mailFailureDoesNotEscapeStatusNotification() {
        UserRepository userRepository = mock(UserRepository.class);
        JavaMailSender mailSender = mock(JavaMailSender.class);
        User owner = new User();
        owner.setId("owner1");
        owner.setEmail("owner@example.test");
        owner.setRole(Role.OWNER);
        when(userRepository.findById("owner1")).thenReturn(Optional.of(owner));
        org.mockito.Mockito.doThrow(new MailSendException("SMTP unavailable"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        BusinessStatusNotifier notifier = new BusinessStatusNotifier(userRepository, mailSender, true);

        assertDoesNotThrow(() -> notifier.notifyStatus("owner1", "Cafe", BusinessStatus.REJECTED, "Missing license"));
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void disabledEmailDoesNotQueryOwnerOrSend() {
        UserRepository userRepository = mock(UserRepository.class);
        JavaMailSender mailSender = mock(JavaMailSender.class);
        BusinessStatusNotifier notifier = new BusinessStatusNotifier(userRepository, mailSender, false);

        notifier.notifyStatus("owner1", "Cafe", BusinessStatus.APPROVED, null);

        org.mockito.Mockito.verifyNoInteractions(userRepository, mailSender);
    }
}

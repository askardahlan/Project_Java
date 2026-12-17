package com.inventori.fnb.service;

import com.inventori.fnb.entity.AlertNotification;
import com.inventori.fnb.entity.User;
import com.inventori.fnb.repository.AlertNotificationRepository;
import com.inventori.fnb.repository.AlertReadRepository;
import com.inventori.fnb.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertInboxServiceTest {
    @Mock AlertNotificationRepository alerts;
    @Mock AlertReadRepository reads;
    @Mock UserRepository users;
    @InjectMocks AlertInboxService service;

    @Test
    void markingReadTwiceStoresOnlyOneUserReadState() {
        AlertNotification alert = mock(AlertNotification.class);
        User user = mock(User.class);
        when(alert.isActive()).thenReturn(true);
        when(alerts.findById(10L)).thenReturn(Optional.of(alert));
        when(users.findById(4L)).thenReturn(Optional.of(user));
        when(reads.existsByAlert_IdAndUser_Id(10L, 4L)).thenReturn(false, true);

        service.markRead(10L, 4L);
        service.markRead(10L, 4L);

        verify(reads, times(1)).save(any());
        verify(reads, times(2)).existsByAlert_IdAndUser_Id(10L, 4L);
    }

    @Test
    void unreadCountCountsOnlyAlertsNotReadByThatUser() {
        AlertNotification unread = mock(AlertNotification.class);
        AlertNotification alreadyRead = mock(AlertNotification.class);
        when(unread.getId()).thenReturn(10L);
        when(alreadyRead.getId()).thenReturn(11L);
        com.inventori.fnb.entity.AlertRead readState = read(11L);
        when(alerts.findByActiveTrue()).thenReturn(java.util.List.of(unread, alreadyRead));
        when(reads.findAllByUser_Id(4L)).thenReturn(java.util.List.of(readState));

        assertEquals(1, service.unreadCount(4L));
    }

    private com.inventori.fnb.entity.AlertRead read(Long alertId) {
        AlertNotification alert = mock(AlertNotification.class);
        when(alert.getId()).thenReturn(alertId);
        User user = mock(User.class);
        return new com.inventori.fnb.entity.AlertRead(alert, user);
    }
}

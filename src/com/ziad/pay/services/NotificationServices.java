package com.ziad.pay.services;

import java.util.List;

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.NotificationTypeTitleMsgDAO;

public interface NotificationServices {
    boolean createNotification(NotificationTypeTitleMsgDAO notification);

    List<String> getSummaryAlerts(int page);

    String getDetails(NotificationDAO notification);

    boolean markAsSeen(int notificationId);
}

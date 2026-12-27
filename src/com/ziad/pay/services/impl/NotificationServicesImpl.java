package com.ziad.pay.services.impl;

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.NotificationTypeTitleMsgDAO;
import com.ziad.pay.DAOs.UserDAO;
import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.mappers.NotificationMapper;
import com.ziad.pay.repository.NotificationRepo;
import com.ziad.pay.repository.impl.NotificationRepoImpl;
import com.ziad.pay.services.NotificationServices;

import java.util.ArrayList;
import java.util.List;

public class NotificationServicesImpl implements NotificationServices {
    private  List<NotificationDAO> notifications ;
	private UserDAO user;
	private NotificationMapper notificationMapper;
	private final NotificationRepo notificationRepo = new NotificationRepoImpl();
    public NotificationServicesImpl(UserDAO user ) {
    	this.user = user;
	}

	// 1. إنشاء وتخزين نوتيفيكيشن جديدة
    @Override
    public boolean createNotification(NotificationTypeTitleMsgDAO notification) {
        if (notification.getTitle() == null || notification.getTitle().isBlank()) {
            throw new IllegalArgumentException("Notification title cannot be empty.");
        }
        if (notification.getMsg() == null || notification.getMsg().isBlank()) {
            throw new IllegalArgumentException("Notification message cannot be empty.");
        }

        NotificationRequestDAO notifi = new NotificationRequestDAO();
        notifi.setType(notification.getType().trim());
        notifi.setTitle(notification.getTitle().trim());
        notifi.setMsg(notification.getMsg().trim());
        notifi.setUser(user.getId());
        notifi.setSeen(false);
        notificationRepo.insertNotification(notifi);
        return true;
    }

    // 2. عرض الرسائل (العنوان + وصف ملخص + Alert)
    @Override
    public List<String> getSummaryAlerts( int page) {
        final int pageSize = 5;
        if (page < 1) {
            throw new IllegalArgumentException("Page number must be 1 or greater.");
        }

        List<String> summaries = new ArrayList<>();
        notifications = notificationRepo.notificatonfindBy(1, user.getId());
        if (notifications == null || notifications.isEmpty()) {
            return summaries;
        }

        int startIndex = (page - 1) * pageSize;
        if (startIndex >= notifications.size()) {
            return summaries; 
        }

        int endIndex = Math.min(startIndex + pageSize, notifications.size());

        for (int i = startIndex; i < endIndex; i++) {
            NotificationDAO n = notifications.get(i);
            String alert = n.isSeen() ? "[SEEN]" : "[ALERT - NEW]";
            String shortDesc = summarize(n.getMsg(), 45);
            summaries.add(
                alert + " #" + n.getId() + " | " + n.getTitle() + " - " + shortDesc
            );
        }

        return summaries;
    }
    // 3. عرض تفاصيل رسالة واحدة بدقة
    @Override
    public String getDetails(NotificationDAO notification) {
         notification =notificationMapper.notificationToNotificationRisponseDAO( notificationRepo.getNotificationById(notification.getId()));
        if (notification == null) {
            throw new IllegalArgumentException("Notification not found with " );
        }
        markAsSeen(notification.getId()) ;
        return "ID: " + notification.getId() + "\n"
             + "Title: " + notification.getTitle() + "\n"
             + "Message: " + notification.getMsg() + "\n";         
    }
    // 4. عمل Seen لرسالة واحدة فقط عند فتحها
    @Override
    public boolean markAsSeen(int notificationId) {
        NotificationDAO n = notificationMapper.notificationToNotificationRisponseDAO(notificationRepo.getNotificationById(notificationId));
        if (n == null) {
            throw new IllegalArgumentException("Notification not found with id: " + notificationId);
        }
        if (!n.isSeen()) {
            n.setSeen(true);
            notificationRepo.notificationUpdateBy(notificationId, 2, n.isSeen());
            return true;
        }
        return false;
    }
    private String summarize(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength).trim() + "...";
    }
}
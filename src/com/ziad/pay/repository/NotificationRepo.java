package com.ziad.pay.repository;

import java.util.List;

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.model.Notification;

public interface NotificationRepo {
	void insertNotification(NotificationRequestDAO notifacationDAO);
	void getAllNotifications();
	Notification getNotificationById(int id);
	List<NotificationDAO> notificatonfindBy(int fieldIndex, Object value);
	boolean notificationUpdateBy(int id, int fieldIndex, Object newValue) ;
	boolean deletenotificationByUserId(int userId);
}

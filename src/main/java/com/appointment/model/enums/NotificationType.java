package com.appointment.model.enums;

public enum NotificationType {
    /** Randevuya katılımcı olarak eklendin — RSVP bekleniyor */
    INVITATION,
    /** Davet ettiğin kişi kabul etti */
    INVITATION_ACCEPTED,
    /** Davet ettiğin kişi reddetti */
    INVITATION_DECLINED,
    /** Randevu güncellendi */
    APPOINTMENT_UPDATED,
    /** Randevu iptal edildi */
    APPOINTMENT_CANCELLED,
    /** Genel bildirim */
    GENERAL
}
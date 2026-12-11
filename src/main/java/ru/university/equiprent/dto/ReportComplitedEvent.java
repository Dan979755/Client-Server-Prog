package ru.university.equiprent.dto;

public record ReportComplitedEvent(String reportId, String status, String downloadUrl) {

}

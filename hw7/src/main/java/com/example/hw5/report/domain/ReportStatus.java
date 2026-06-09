package com.example.hw5.report.domain;

public enum ReportStatus {
    FORMING("Формируется"),
    FORMED("Сформирован"),
    FORMATION_ERROR("Ошибка формирования"),
    NOT_FORMED("Не сформирован");

    private final String displayName;

    ReportStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

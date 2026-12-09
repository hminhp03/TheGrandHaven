package com.grandhaven.service.impl;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * ConnectionSource — Nguồn Connection cho transaction của Service Module 4.
 *
 * <p>Layer:   Service (hạ tầng)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC18, UC19
 * <p>BR:      Không có
 * <p>Actor:   —
 *
 * <p>Mặc định là {@code DbContext::getConnection}; unit test truyền Connection giả để chạy không cần DB.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
@FunctionalInterface
public interface ConnectionSource {
    Connection open() throws SQLException;
}

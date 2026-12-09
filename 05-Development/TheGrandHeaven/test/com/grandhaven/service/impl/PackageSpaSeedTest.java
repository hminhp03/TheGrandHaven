package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kiểm tra dữ liệu seed {@code package_spa_inclusion} trong {@code resort.sql}: credit gắn với đúng dịch vụ ghi trong gói.
 * Các dịch vụ cùng nhóm lựa chọn ({@code choice_group}) dùng chung một hạn mức nên phải cùng thời lượng, nếu không một
 * buổi 30 phút sẽ trừ vào hạn mức của buổi 60 phút. Test tự bỏ qua khi không tìm thấy file SQL.
 */
class PackageSpaSeedTest {

    private static final Pattern SERVICE_ID = Pattern.compile("^\\((\\d+), N'");
    private static final Pattern DURATION = Pattern.compile("^\\s*(\\d+), \\d+\\.\\d{2}, N'[^']+', [01]\\)[,;]\\s*$");
    private static final Pattern INCLUSION = Pattern
            .compile("\\((\\d+), (\\d+), (\\d+), (\\d+), N'(\\w+)', (?:N'(\\w+)'|NULL)\\)");

    private static Path findSql() {
        for (String candidate : new String[] {"../../03-Design/Database/resort.sql", "03-Design/Database/resort.sql",
            "../03-Design/Database/resort.sql"}) {
            Path path = Path.of(candidate);
            if (Files.isRegularFile(path)) {
                return path;
            }
        }
        return null;
    }

    private static List<String> block(List<String> lines, String start, String end) {
        List<String> result = new ArrayList<>();
        boolean inside = false;
        for (String line : lines) {
            if (!inside && line.startsWith(start)) {
                inside = true;
            } else if (inside && line.startsWith(end)) {
                break;
            } else if (inside) {
                result.add(line);
            }
        }
        return result;
    }

    @Test
    @DisplayName("Nhóm lựa chọn trong package_spa_inclusion chỉ gồm dịch vụ cùng thời lượng")
    void choiceGroupsShareOneDuration() throws IOException {
        Path sql = findSql();
        assumeTrue(sql != null, "Không thấy resort.sql — bỏ qua");
        List<String> lines = Files.readAllLines(sql, StandardCharsets.UTF_8);

        Map<Integer, Integer> durationByService = new HashMap<>();
        int currentId = -1;
        for (String line : block(lines, "INSERT INTO spa_service", "SET IDENTITY_INSERT spa_service OFF")) {
            Matcher id = SERVICE_ID.matcher(line);
            if (id.find()) {
                currentId = Integer.parseInt(id.group(1));
            }
            Matcher duration = DURATION.matcher(line);
            if (duration.matches() && currentId > 0) {
                durationByService.put(currentId, Integer.parseInt(duration.group(1)));
            }
        }
        assertFalse(durationByService.isEmpty(), "Không đọc được thời lượng dịch vụ spa từ resort.sql");

        Map<String, Set<Integer>> durationsByGroup = new HashMap<>();
        int rows = 0;
        for (String line : block(lines, "INSERT INTO package_spa_inclusion", "SET IDENTITY_INSERT package_spa_inclusion OFF")) {
            Matcher row = INCLUSION.matcher(line);
            if (!row.find()) {
                continue;
            }
            rows++;
            String group = row.group(6);
            if (group == null) {
                continue;
            }
            int packageId = Integer.parseInt(row.group(2));
            int serviceId = Integer.parseInt(row.group(3));
            Integer duration = durationByService.get(serviceId);
            assertTrue(duration != null, "Dịch vụ " + serviceId + " không có trong seed spa_service");
            durationsByGroup.computeIfAbsent(packageId + "/" + group, k -> new HashSet<>()).add(duration);
        }
        assertTrue(rows > 0, "Không đọc được dòng package_spa_inclusion nào");
        durationsByGroup.forEach((key, durations) -> assertTrue(durations.size() == 1,
                "Gói/nhóm " + key + " trộn nhiều thời lượng " + durations + ": nhóm chỉ được chứa dịch vụ cùng thời lượng"));
    }
}

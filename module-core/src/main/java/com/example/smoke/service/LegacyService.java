package com.example.smoke.service;

import com.example.smoke.entity.LegacyEntity;
import org.apache.commons.lang.StringUtils;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Stack;
import java.util.Vector;

/**
 * Legacy service class demonstrating patterns that need modernization:
 * - java.util.Date -> java.time.Instant/LocalDate
 * - Calendar -> LocalDateTime
 * - SimpleDateFormat -> DateTimeFormatter
 * - try-finally -> try-with-resources
 * - Vector -> ArrayList
 * - Stack -> ArrayDeque
 * - commons-lang -> commons-lang3
 */
public class LegacyService {

    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    // Legacy pattern: Vector field - should use ArrayList or synchronizedList
    private Vector<LegacyEntity> entityCache = new Vector<LegacyEntity>();

    // Legacy pattern: Stack - should use ArrayDeque
    private Stack<String> operationHistory = new Stack<String>();

    public LegacyService() {
        // Initialize with default capacity
    }

    /**
     * Legacy pattern: Date and Calendar usage - should use java.time API
     */
    public String getCurrentTimestamp() {
        Date now = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT, Locale.US);
        return formatter.format(now);
    }

    /**
     * Legacy pattern: Calendar manipulation - should use LocalDateTime
     */
    public Date getDatePlusDays(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    /**
     * Legacy pattern: SimpleDateFormat parsing - should use DateTimeFormatter
     */
    public Date parseDate(String dateString) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT, Locale.US);
        return formatter.parse(dateString);
    }

    /**
     * Legacy pattern: Date.getTime() for epoch millis - should use Instant
     */
    public long getEpochMillis(Date date) {
        return date.getTime();
    }

    /**
     * Legacy pattern: new Date(millis) - should use Instant.ofEpochMilli
     */
    public Date fromEpochMillis(long millis) {
        return new Date(millis);
    }

    /**
     * Legacy pattern: try-finally for resource management - should use try-with-resources
     */
    public String readFirstLine(String filePath) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        try {
            return reader.readLine();
        } finally {
            reader.close();
        }
    }

    /**
     * Legacy pattern: nested try-finally - should use try-with-resources
     */
    public void copyFile(String source, String dest) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(source));
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(dest));
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    writer.println(line);
                }
            } finally {
                writer.close();
            }
        } finally {
            reader.close();
        }
    }

    /**
     * Legacy pattern: multiple resources in try-finally
     */
    public List<String> readAllLines(String filePath) throws IOException {
        List<String> lines = new ArrayList<String>();
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } finally {
            reader.close();
        }
        return lines;
    }

    /**
     * Uses Vector - legacy synchronized collection
     */
    public void cacheEntity(LegacyEntity entity) {
        if (entity != null) {
            entityCache.add(entity);
            operationHistory.push("cached:" + entity.getName());
        }
    }

    /**
     * Returns entities from Vector cache
     */
    public Vector<LegacyEntity> getCachedEntities() {
        return entityCache;
    }

    /**
     * Uses Stack operations - should use ArrayDeque
     */
    public String getLastOperation() {
        if (!operationHistory.isEmpty()) {
            return operationHistory.peek();
        }
        return null;
    }

    /**
     * Uses Stack pop - should use ArrayDeque
     */
    public String undoLastOperation() {
        if (!operationHistory.isEmpty()) {
            return operationHistory.pop();
        }
        return null;
    }

    /**
     * Uses commons-lang StringUtils - should use commons-lang3
     */
    public LegacyEntity createEntity(String name, String description) {
        String safeName = StringUtils.defaultIfEmpty(name, "Unnamed");
        String safeDesc = StringUtils.trimToEmpty(description);

        LegacyEntity entity = new LegacyEntity(safeName);
        if (StringUtils.isNotBlank(safeDesc)) {
            entity.setDescription(safeDesc);
        }
        return entity;
    }

    /**
     * Process entities with legacy date formatting
     */
    public String generateReport(List<LegacyEntity> entities) {
        StringBuffer report = new StringBuffer();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        report.append("Report generated: ");
        report.append(dateFormat.format(new Date()));
        report.append("\n");
        report.append("Total entities: ");
        report.append(entities.size());
        report.append("\n\n");

        for (LegacyEntity entity : entities) {
            report.append("- ");
            report.append(entity.buildSummary());
            report.append("\n");
        }

        return report.toString();
    }

    /**
     * Method implementing Comparable contract - missing @Override
     */
    public int compareTo(LegacyService other) {
        return this.entityCache.size() - other.entityCache.size();
    }

    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LegacyService that = (LegacyService) obj;
        return entityCache.size() == that.entityCache.size();
    }

    public int hashCode() {
        return entityCache.size();
    }
}

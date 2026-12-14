package ru.urfu.proj.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.urfu.proj.exception.InvalidReportNameException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CorrelationReportHistory {
    private static final Path HISTORY_FILE = Path.of("correlation-reports.json");
    private static final TypeReference<Map<String, CorrelationReport>> HISTORY_TYPE =
            new TypeReference<Map<String, CorrelationReport>>() {};

    private final ObjectMapper json = new ObjectMapper();
    private final Map<String, CorrelationReport> reports = new LinkedHashMap<>();

    public CorrelationReportHistory() throws IOException {
        if (Files.exists(HISTORY_FILE)) {
            reports.putAll(json.readValue(HISTORY_FILE.toFile(), HISTORY_TYPE));
        }
    }

    public boolean isEmpty() {
        return reports.isEmpty();
    }

    public boolean contains(String name) {
        return reports.containsKey(name);
    }

    public Set<String> reportNames() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(reports.keySet()));
    }

    public CorrelationReport get(String name) {
        return reports.get(name);
    }

    public void add(CorrelationReport report) throws IOException {
        Objects.requireNonNull(report, "Report must not be null");
        if (contains(report.name())) {
            throw new InvalidReportNameException(
                    "The name '" + report.name() + "' is already used by another report.");
        }

        reports.put(report.name(), report);
        try {
            json.writeValue(HISTORY_FILE.toFile(), reports);
        } catch (IOException e) {
            reports.remove(report.name());
            throw e;
        }
    }
}

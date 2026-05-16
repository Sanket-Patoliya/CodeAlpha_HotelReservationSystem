package com.staynest.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * File-based booking event log (JSON). Complements PostgreSQL for assignment File I/O requirement.
 */
@Component
@Slf4j
public class FileBookingDataStore implements BookingDataStore {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Value("${app.booking.file:data/bookings-store.json}")
    private String filePath;

    private Path storagePath;

    @PostConstruct
    void init() throws IOException {
        storagePath = Path.of(filePath);
        Files.createDirectories(storagePath.getParent());
        if (!Files.exists(storagePath)) {
            Files.writeString(storagePath, "[]");
            log.info("Created booking file store at {}", storagePath.toAbsolutePath());
        }
    }

    @Override
    public synchronized void saveEvent(BookingRecord record) {
        List<BookingRecord> events = new ArrayList<>(loadAllEvents());
        events.add(record);
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(storagePath.toFile(), events);
        } catch (IOException e) {
            log.error("Failed to write booking event to file", e);
            throw new IllegalStateException("Could not persist booking to file store", e);
        }
    }

    @Override
    public synchronized List<BookingRecord> loadAllEvents() {
        try {
            if (!Files.exists(storagePath) || Files.size(storagePath) == 0) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(storagePath.toFile(), new TypeReference<List<BookingRecord>>() {});
        } catch (IOException e) {
            log.warn("Could not read booking file, returning empty list", e);
            return new ArrayList<>();
        }
    }
}

package com.staynest.storage;

import java.util.List;

/**
 * Abstraction for persisting booking events (File I/O implementation).
 */
public interface BookingDataStore {

    void saveEvent(BookingRecord record);

    List<BookingRecord> loadAllEvents();
}

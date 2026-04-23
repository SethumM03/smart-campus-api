package com.smartcampus.api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.smartcampus.api.exception.SensorUnavailableException;
import com.smartcampus.api.model.Sensor;
import com.smartcampus.api.model.SensorReading;
import com.smartcampus.api.store.DataStore;

public class SensorReadingService {

    private final DataStore dataStore = DataStore.getInstance();
    private final SensorService sensorService = new SensorService();

    public List<SensorReading> getReadingsForSensor(String sensorId) {
        sensorService.getSensorById(sensorId);
        return new ArrayList<>(dataStore.getOrCreateReadingList(sensorId));
    }

    public SensorReading addReading(String sensorId, SensorReading reading) {
        Sensor sensor = sensorService.getSensorById(sensorId);

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor '" + sensorId + "' is under maintenance and cannot accept new readings."
            );
        }

        validateReading(reading);

        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }

        if (reading.getTimestamp() <= 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        List<SensorReading> readings = dataStore.getOrCreateReadingList(sensorId);
        synchronized (readings) {
            readings.add(reading);
        }

        sensorService.updateCurrentValue(sensorId, reading.getValue());
        return reading;
    }

    private void validateReading(SensorReading reading) {
        if (reading == null) {
            throw new IllegalArgumentException("Reading payload cannot be null.");
        }
    }
}
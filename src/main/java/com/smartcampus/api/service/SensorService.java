package com.smartcampus.api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.smartcampus.api.exception.LinkedResourceNotFoundException;
import com.smartcampus.api.exception.ResourceNotFoundException;
import com.smartcampus.api.model.Room;
import com.smartcampus.api.model.Sensor;
import com.smartcampus.api.store.DataStore;

public class SensorService {

    private final DataStore dataStore = DataStore.getInstance();

    public List<Sensor> getAllSensors(String type) {
        List<Sensor> sensors = new ArrayList<>(dataStore.getSensors().values());

        if (type == null || type.trim().isEmpty()) {
            return sensors;
        }

        String normalizedType = type.trim().toLowerCase(Locale.ROOT);

        return sensors.stream()
                .filter(sensor -> sensor.getType() != null
                        && sensor.getType().trim().toLowerCase(Locale.ROOT).equals(normalizedType))
                .collect(Collectors.toList());
    }

    public Sensor getSensorById(String sensorId) {
        Sensor sensor = dataStore.getSensors().get(sensorId);

        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor with id '" + sensorId + "' was not found.");
        }

        return sensor;
    }

    public Sensor createSensor(Sensor sensor) {
        validateSensor(sensor);

        if (dataStore.getSensors().containsKey(sensor.getId())) {
            throw new IllegalArgumentException("A sensor with id '" + sensor.getId() + "' already exists.");
        }

        Room room = dataStore.getRooms().get(sensor.getRoomId());

        if (room == null) {
            throw new LinkedResourceNotFoundException(
                    "Cannot create sensor because roomId '" + sensor.getRoomId() + "' does not exist."
            );
        }

        dataStore.getSensors().put(sensor.getId(), sensor);

        synchronized (room) {
            room.getSensorIds().add(sensor.getId());
        }

        dataStore.getOrCreateReadingList(sensor.getId());

        return sensor;
    }

    public void updateCurrentValue(String sensorId, double value) {
        Sensor sensor = getSensorById(sensorId);
        sensor.setCurrentValue(value);
    }

    private void validateSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor payload cannot be null.");
        }

        if (isBlank(sensor.getId())) {
            throw new IllegalArgumentException("Sensor id is required.");
        }

        if (isBlank(sensor.getType())) {
            throw new IllegalArgumentException("Sensor type is required.");
        }

        if (isBlank(sensor.getStatus())) {
            throw new IllegalArgumentException("Sensor status is required.");
        }

        if (isBlank(sensor.getRoomId())) {
            throw new IllegalArgumentException("Sensor roomId is required.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
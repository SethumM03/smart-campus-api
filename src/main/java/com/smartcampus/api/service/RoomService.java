package com.smartcampus.api.service;

import java.util.ArrayList;
import java.util.List;

import com.smartcampus.api.exception.ResourceNotFoundException;
import com.smartcampus.api.exception.RoomNotEmptyException;
import com.smartcampus.api.model.Room;
import com.smartcampus.api.store.DataStore;

public class RoomService {

    private final DataStore dataStore = DataStore.getInstance();

    public List<Room> getAllRooms() {
        return new ArrayList<>(dataStore.getRooms().values());
    }

    public Room getRoomById(String roomId) {
        Room room = dataStore.getRooms().get(roomId);
        if (room == null) {
            throw new ResourceNotFoundException("Room with id '" + roomId + "' was not found.");
        }
        return room;
    }

    public Room createRoom(Room room) {
        validateRoom(room);

        if (dataStore.getRooms().containsKey(room.getId())) {
            throw new IllegalArgumentException("A room with id '" + room.getId() + "' already exists.");
        }

        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }

        dataStore.getRooms().put(room.getId(), room);
        return room;
    }

    public void deleteRoom(String roomId) {
        Room room = getRoomById(roomId);

        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                    "Room '" + roomId + "' cannot be deleted because sensors are still assigned to it."
            );
        }

        dataStore.getRooms().remove(roomId);
    }

    private void validateRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room payload cannot be null.");
        }
        if (isBlank(room.getId())) {
            throw new IllegalArgumentException("Room id is required.");
        }
        if (isBlank(room.getName())) {
            throw new IllegalArgumentException("Room name is required.");
        }
        if (room.getCapacity() <= 0) {
            throw new IllegalArgumentException("Room capacity must be greater than zero.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
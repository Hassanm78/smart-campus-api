package com.smartcampus;

public class RoomNotEmptyException extends RuntimeException {

    private String roomId;

    public RoomNotEmptyException(String roomId) {
        super("Room " + roomId + " still has active sensors assigned to it");
        this.roomId = roomId;
    }

    public String getRoomId() {
        return roomId;
    }
}
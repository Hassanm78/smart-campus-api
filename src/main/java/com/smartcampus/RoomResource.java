package com.smartcampus;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    // Our in-memory "database" - static so it persists across requests
    public static Map<String, Room> rooms = new HashMap<>();

    // GET /api/v1/rooms - Get all rooms
    @GET
    public Response getAllRooms() {
        List<Room> roomList = new ArrayList<>(rooms.values());
        return Response.ok(roomList).build();
    }

    // POST /api/v1/rooms - Create a new room
    @POST
    public Response createRoom(Room room) {
        // Check if room with same ID already exists
        if (rooms.containsKey(room.getId())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Room with ID " + room.getId() + " already exists");
            return Response.status(409).entity(error).build();
        }

        rooms.put(room.getId(), room);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Room created successfully");
        response.put("id", room.getId());
        return Response.status(201).entity(response).build();
    }

    // GET /api/v1/rooms/{roomId} - Get a specific room
    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = rooms.get(roomId);

        if (room == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Room not found with ID: " + roomId);
            return Response.status(404).entity(error).build();
        }

        return Response.ok(room).build();
    }

    // DELETE /api/v1/rooms/{roomId} - Delete a room
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = rooms.get(roomId);

        // Check if room exists
        if (room == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Room not found with ID: " + roomId);
            return Response.status(404).entity(error).build();
        }

        // Safety check - cannot delete room if it has sensors
        if (!room.getSensorIds().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Cannot delete room - it still has active sensors assigned to it");
            error.put("roomId", roomId);
            error.put("sensorCount", String.valueOf(room.getSensorIds().size()));
            return Response.status(409).entity(error).build();
        }

        rooms.remove(roomId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Room deleted successfully");
        response.put("id", roomId);
        return Response.ok(response).build();
    }
}
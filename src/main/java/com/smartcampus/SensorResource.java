package com.smartcampus;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    // Our in-memory "database" for sensors - static so it persists across requests
    public static Map<String, Sensor> sensors = new HashMap<>();

    // GET /api/v1/sensors - Get all sensors, with optional type filter
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensorList = new ArrayList<>(sensors.values());

        // If type query parameter is provided, filter the list
        if (type != null && !type.isEmpty()) {
            List<Sensor> filtered = new ArrayList<>();
            for (Sensor sensor : sensorList) {
                if (sensor.getType().equalsIgnoreCase(type)) {
                    filtered.add(sensor);
                }
            }
            return Response.ok(filtered).build();
        }

        return Response.ok(sensorList).build();
    }

    // GET /api/v1/sensors/{sensorId} - Get a specific sensor
    @GET
    @Path("/{sensorId}")
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensors.get(sensorId);

        if (sensor == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Sensor not found with ID: " + sensorId);
            return Response.status(404).entity(error).build();
        }

        return Response.ok(sensor).build();
    }

    // POST /api/v1/sensors - Register a new sensor
    @POST
    public Response createSensor(Sensor sensor) {

        // Check if sensor with same ID already exists
        if (sensors.containsKey(sensor.getId())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Sensor with ID " + sensor.getId() + " already exists");
            return Response.status(409).entity(error).build();
        }

        // Validate that the roomId exists in our rooms map
        if (sensor.getRoomId() == null || !RoomResource.rooms.containsKey(sensor.getRoomId())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Room with ID " + sensor.getRoomId() + " does not exist");
            error.put("hint", "Please create the room first before assigning sensors to it");
            return Response.status(422).entity(error).build();
        }

        // Validate status is one of the allowed values
        String status = sensor.getStatus();
        if (status == null || (!status.equals("ACTIVE") && !status.equals("MAINTENANCE") && !status.equals("OFFLINE"))) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid status. Must be ACTIVE, MAINTENANCE, or OFFLINE");
            return Response.status(400).entity(error).build();
        }

        // Save the sensor
        sensors.put(sensor.getId(), sensor);

        // Update the room's sensorIds list to link the sensor to the room
        Room room = RoomResource.rooms.get(sensor.getRoomId());
        room.getSensorIds().add(sensor.getId());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Sensor created successfully");
        response.put("id", sensor.getId());
        response.put("roomId", sensor.getRoomId());
        return Response.status(201).entity(response).build();
    }

    // Sub-resource locator for readings - delegates to SensorReadingResource
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}
package com.smartcampus;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    public static Map<String, List<SensorReading>> readings = new HashMap<>();

    private String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public Response getReadings() {
        Sensor sensor = SensorResource.sensors.get(sensorId);

        if (sensor == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Sensor not found with ID: " + sensorId);
            return Response.status(404).entity(error).build();
        }

        List<SensorReading> sensorReadings = readings.getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(sensorReadings).build();
    }

    @POST
    public Response addReading(SensorReading reading) {
        Sensor sensor = SensorResource.sensors.get(sensorId);

        if (sensor == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Sensor not found with ID: " + sensorId);
            return Response.status(404).entity(error).build();
        }

        if (sensor.getStatus().equals("MAINTENANCE")) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Sensor " + sensorId + " is currently under MAINTENANCE and cannot accept readings");
            error.put("sensorId", sensorId);
            error.put("status", sensor.getStatus());
            return Response.status(403).entity(error).build();
        }

        if (sensor.getStatus().equals("OFFLINE")) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Sensor " + sensorId + " is OFFLINE and cannot accept readings");
            error.put("sensorId", sensorId);
            error.put("status", sensor.getStatus());
            return Response.status(403).entity(error).build();
        }

        if (reading.getId() == null || reading.getId().isEmpty()) {
            reading.setId(java.util.UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        readings.computeIfAbsent(sensorId, k -> new ArrayList<>()).add(reading);

        sensor.setCurrentValue(reading.getValue());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Reading recorded successfully");
        response.put("sensorId", sensorId);
        response.put("readingId", reading.getId());
        response.put("value", reading.getValue());
        response.put("timestamp", reading.getTimestamp());
        return Response.status(201).entity(response).build();
    }
}
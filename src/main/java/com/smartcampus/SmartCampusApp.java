package com.smartcampus;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api/v1")
public class SmartCampusApp extends Application {
    // Jersey automatically scans and registers all resource classes
    // in the com.smartcampus package via the config.packages() call in Main.java
}
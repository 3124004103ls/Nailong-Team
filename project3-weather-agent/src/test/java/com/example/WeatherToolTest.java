package com.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WeatherToolTest {
    @Test
    void testWeatherToolExists() {
        WeatherTool tool = new WeatherTool();
        assertNotNull(tool);
    }
}
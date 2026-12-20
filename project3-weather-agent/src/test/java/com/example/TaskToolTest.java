package com.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TaskToolTest {
    @Test
    void testTaskToolExists() {
        TaskTool tool = new TaskTool();
        assertNotNull(tool);
    }
}
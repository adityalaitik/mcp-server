package com.example.mcp.model;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

/**
 * Represents the definition of a tool.
 */
@Data
@Builder
public class ToolDefinition {
    private String name;
    private String description;
    private Map<String, Object> inputSchema;
}

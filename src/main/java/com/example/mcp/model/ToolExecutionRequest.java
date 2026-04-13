package com.example.mcp.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Map;

@Data
public class ToolExecutionRequest {
    @NotBlank(message = "Tool name cannot be blank")
    private String tool;
    
    @NotNull(message = "Input parameters cannot be null")
    private Map<String, Object> input;
}

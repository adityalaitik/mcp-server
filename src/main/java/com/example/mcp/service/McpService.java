package com.example.mcp.service;

import com.example.mcp.exception.ToolExecutionException;
import com.example.mcp.model.ToolDefinition;
import com.example.mcp.model.ToolExecutionRequest;
import com.example.mcp.model.ToolExecutionResponse;
import com.example.mcp.registry.ToolRegistry;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class McpService {

    private final ToolRegistry toolRegistry;
    private final ObjectMapper objectMapper;

    public List<ToolDefinition> listTools() {
        return toolRegistry.listTools();
    }

    public ToolExecutionResponse executeTool(ToolExecutionRequest request) {
        String toolName = request.getTool();
        Map<String, Object> input = request.getInput();
        log.info("Executing tool: {}", toolName);

        ToolRegistry.ToolExecutor executor = toolRegistry.getToolExecutor(toolName);

        // Validate input against schema
        validateInput(input, executor.schemaString());

        try {
            Object result;
            Class<?>[] parameterTypes = executor.method().getParameterTypes();
            
            if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(Map.class)) {
                 result = executor.method().invoke(executor.bean(), input);
            } else if (parameterTypes.length == 1) {
                 Object param = objectMapper.convertValue(input, parameterTypes[0]);
                 result = executor.method().invoke(executor.bean(), param);
            } else {
                 throw new ToolExecutionException("Unsupported method signature for tool: " + toolName + ". Expected a single parameter (Map or POJO).");
            }

            log.info("Successfully executed tool: {}", toolName);
            return new ToolExecutionResponse(result);
        } catch (Exception e) {
            log.error("Error executing tool {}: {}", toolName, e.getMessage());
            throw new ToolExecutionException("Error executing tool: " + e.getMessage(), e);
        }
    }

    private void validateInput(Map<String, Object> input, String schemaString) {
        if (schemaString == null || schemaString.isBlank() || "{}".equals(schemaString)) {
            return; // No validation needed
        }
        try {
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaString);
            
            JsonNode inputNode = objectMapper.valueToTree(input);
            Set<ValidationMessage> validationResult = schema.validate(inputNode);

            if (!validationResult.isEmpty()) {
                StringBuilder errors = new StringBuilder();
                validationResult.forEach(vm -> errors.append(vm.getMessage()).append("; "));
                throw new IllegalArgumentException("Input validation failed: " + errors.toString());
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("Schema validation setup failed", e);
            throw new ToolExecutionException("Internal error during input validation", e);
        }
    }
}

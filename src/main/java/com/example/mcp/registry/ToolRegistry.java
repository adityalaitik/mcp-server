package com.example.mcp.registry;

import com.example.mcp.annotation.McpTool;
import com.example.mcp.model.ToolDefinition;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class ToolRegistry implements SmartInitializingSingleton {

    private final ApplicationContext applicationContext;
    private final ObjectMapper objectMapper;
    
    // Stores tool definitions for listing
    private final Map<String, ToolDefinition> toolDefinitions = new HashMap<>();
    
    // Stores the target bean and method for execution
    private final Map<String, ToolExecutor> toolExecutors = new HashMap<>();

    @Override
    public void afterSingletonsInstantiated() {
        log.info("Scanning for MCP tools...");
        // Get all beans in the application context
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        
        for (String beanName : beanNames) {
            try {
                Object bean = applicationContext.getBean(beanName);
                // Get the actual class (handling potential CGLIB proxies)
                Class<?> targetClass = bean.getClass();
                Method[] methods = targetClass.getDeclaredMethods();
                
                for (Method method : methods) {
                    if (method.isAnnotationPresent(McpTool.class)) {
                        McpTool toolAnnotation = method.getAnnotation(McpTool.class);
                        registerTool(bean, method, toolAnnotation);
                    }
                }
            } catch (Exception e) {
                // Skip beans that cannot be initialized or accessed
                log.trace("Skipping bean '{}' during tool scan: {}", beanName, e.getMessage());
            }
        }
        log.info("Registered {} tools", toolDefinitions.size());
    }

    private void registerTool(Object bean, Method method, McpTool annotation) {
        String toolName = annotation.name();
        if (toolExecutors.containsKey(toolName)) {
            throw new IllegalStateException("Duplicate tool name found: " + toolName);
        }

        Map<String, Object> schema = parseSchema(annotation.inputSchema());

        ToolDefinition definition = ToolDefinition.builder()
                .name(toolName)
                .description(annotation.description())
                .inputSchema(schema)
                .build();

        toolDefinitions.put(toolName, definition);
        toolExecutors.put(toolName, new ToolExecutor(bean, method, annotation.inputSchema()));
        log.info("Registered tool: {}", toolName);
    }

    private Map<String, Object> parseSchema(String schemaString) {
        try {
            return objectMapper.readValue(schemaString, Map.class);
        } catch (Exception e) {
            log.warn("Failed to parse schema for tool. Defaulting to empty schema. Schema: {}", schemaString);
            return new HashMap<>();
        }
    }

    public List<ToolDefinition> listTools() {
        return new ArrayList<>(toolDefinitions.values());
    }

    public ToolExecutor getToolExecutor(String toolName) {
        ToolExecutor executor = toolExecutors.get(toolName);
        if (executor == null) {
            throw new IllegalArgumentException("Tool not found: " + toolName);
        }
        return executor;
    }

    public record ToolExecutor(Object bean, Method method, String schemaString) {}
}

package com.example.mcp.controller;

import com.example.mcp.model.ToolDefinition;
import com.example.mcp.model.ToolExecutionRequest;
import com.example.mcp.model.ToolExecutionResponse;
import com.example.mcp.service.McpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
public class McpController {

    private final McpService mcpService;

    @GetMapping("/tools")
    public ResponseEntity<List<ToolDefinition>> listTools() {
        return ResponseEntity.ok(mcpService.listTools());
    }

    @PostMapping("/execute")
    public ResponseEntity<ToolExecutionResponse> executeTool(@Valid @RequestBody ToolExecutionRequest request) {
        return ResponseEntity.ok(mcpService.executeTool(request));
    }
}

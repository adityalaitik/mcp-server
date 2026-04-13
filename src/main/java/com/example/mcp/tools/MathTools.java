package com.example.mcp.tools;

import com.example.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MathTools {

    @McpTool(
            name = "calculateSum",
            description = "Adds two numbers together",
            inputSchema = """
            {
              "type": "object",
              "properties": {
                "a": { "type": "number", "description": "First number" },
                "b": { "type": "number", "description": "Second number" }
              },
              "required": ["a", "b"]
            }
            """
    )
    public Object calculateSum(Map<String, Object> args) {
        Number a = (Number) args.get("a");
        Number b = (Number) args.get("b");
        
        if (a == null || b == null) {
            throw new IllegalArgumentException("Parameters 'a' and 'b' are required");
        }
        
        return a.doubleValue() + b.doubleValue();
    }
}

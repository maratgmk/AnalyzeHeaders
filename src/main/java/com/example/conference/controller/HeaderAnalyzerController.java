package com.example.conference.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/headers")
public class HeaderAnalyzerController {

    @GetMapping("/analyze")
    public ResponseEntity<?> analyzeHeaders(HttpServletRequest request, HttpServletResponse response) {
        Map<String, String> xHeaders = new LinkedHashMap<>();
        
        Enumeration<String> headerNames = request.getHeaderNames();
        
        if (headerNames == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No headers found in request"));
        }
        
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            
            if (headerName != null && headerName.length() >= 2) {
                String prefix = headerName.substring(0, 2);
                
                if (prefix.equalsIgnoreCase("х-")) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("error", "Header starts with Cyrillic 'х' instead of Latin 'x': " + headerName));
                }
                
                if (headerName.toLowerCase().startsWith("x-")) {
                    String headerValue = request.getHeader(headerName);
                    xHeaders.put(headerName, headerValue);
                }
            }
        }
        
        if (xHeaders.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No headers starting with 'x-' found"));
        }
        
        List<Map<String, String>> headerList = new ArrayList<>();
        for (Map.Entry<String, String> entry : xHeaders.entrySet()) {
            Map<String, String> headerPair = new LinkedHashMap<>();
            headerPair.put("name", entry.getKey());
            headerPair.put("value", entry.getValue());
            headerList.add(headerPair);
        }
        
        return ResponseEntity.ok(Map.of(
                "message", "Found " + xHeaders.size() + " header(s) starting with 'x-'",
                "headers", headerList
        ));
    }
}

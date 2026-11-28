package io.github.shenshiweinixiong.officebench;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class CasesController {
    private final ObjectMapper mapper;
    private final JsonNode cases;
    private final JsonNode results;
    private final JsonNode structure;

    public CasesController(ObjectMapper mapper) throws IOException {
        this.mapper = mapper;
        this.cases = load("case1-10.json");
        this.results = load("results1-10.json");
        this.structure = load("structure.json");
        if (cases.size() != 10 || results.size() != 10 || structure.path("nodes").size() != 8) {
            throw new IllegalStateException("Ten cases, ten results and eight structure nodes are required");
        }
        for (int i = 0; i < 10; i++) {
            if (results.get(i) == null || !cases.get(i).path("id").asText().equals(results.get(i).path("id").asText())) {
                throw new IllegalStateException("Case/result IDs must match in order");
            }
        }
    }

    private JsonNode load(String name) throws IOException {
        try (InputStream input = new ClassPathResource(name).getInputStream()) {
            return mapper.readTree(input);
        }
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> value = new LinkedHashMap<>();
        value.put("status", "ok");
        value.put("caseCount", cases.size());
        value.put("mode", "recorded evidence; use the Python runner for fresh executions");
        return value;
    }

    @GetMapping("/cases")
    public JsonNode cases() {
        return cases;
    }

    @GetMapping("/structure")
    public JsonNode structure() {
        return structure;
    }

    @GetMapping("/results")
    public JsonNode results() {
        return results;
    }

    @GetMapping("/cases/{number}")
    public Map<String, JsonNode> caseByNumber(@PathVariable int number) {
        if (number < 1 || number > cases.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Case not found");
        }
        Map<String, JsonNode> data = new LinkedHashMap<>();
        data.put("case", cases.get(number - 1));
        data.put("result", results.get(number - 1));
        return data;
    }

    @PostMapping("/cases/{number}/inspect")
    public Map<String, Object> inspect(@PathVariable int number, @RequestBody JsonNode request) {
        Map<String, JsonNode> entry = caseByNumber(number);
        JsonNode graph = request.path("graph");
        if (!graph.isObject() || !graph.path("nodes").equals(structure.path("nodes")) || !graph.path("edges").equals(structure.path("edges"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Graph must equal the human-approved structure");
        }
        List<String> events = new ArrayList<>();
        JsonNode result = entry.get("result");
        for (JsonNode event : result.path("events")) {
            events.add(event.path("node").asText() + ": " + event.path("state").asText());
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", entry.get("case").path("id").asText());
        response.put("mode", "replay of a previously recorded run; no new OfficeBench execution");
        response.put("status", result.path("status").asText());
        response.put("events", events);
        response.put("result", result);
        return response;
    }
}

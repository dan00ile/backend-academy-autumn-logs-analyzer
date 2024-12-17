package backend.academy.logProcessing;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class LogReport {
    private int totalRequests;
    private Map<String, Integer> topResources;
    private Map<Integer, Integer> statusCounts;
    private double averageResponseSize;
    private double percentile95ResponseSize;
    private final Map<String, Integer> topIPs;
    private final Map<String, Integer> topUserAgents;
}

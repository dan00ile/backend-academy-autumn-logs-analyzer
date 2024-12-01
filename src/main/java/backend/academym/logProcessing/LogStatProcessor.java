package backend.academym.logProcessing;

import com.datadoghq.sketch.ddsketch.DDSketch;
import com.datadoghq.sketch.ddsketch.DDSketches;
import com.google.common.util.concurrent.AtomicDouble;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class LogStatProcessor {
    @SuppressWarnings("MagicNumber")
    public LogReport generateReport(Stream<LogRecord> logRecords) {
        final DDSketch ddSketch = DDSketches.unboundedDense(0.01);
        final AtomicInteger totalRequests = new AtomicInteger(0);
        final AtomicDouble totalResponseSize = new AtomicDouble(0.0);
        final Map<String, Integer> resourceCounts = new HashMap<>();
        final Map<Integer, Integer> statusCounts = new LinkedHashMap<>();
        final Map<String, Integer> ipCounts = new HashMap<>();
        final Map<String, Integer> userAgentCounts = new HashMap<>();

        logRecords.forEach(logRecord -> {
            totalRequests.addAndGet(1);

            resourceCounts.merge(logRecord.requestUri(), 1, Integer::sum);
            statusCounts.merge(logRecord.status(), 1, Integer::sum);
            ipCounts.merge(logRecord.remoteAddr(), 1, Integer::sum);
            userAgentCounts.merge(logRecord.httpUserAgent(), 1, Integer::sum);

            totalResponseSize.addAndGet(logRecord.bodyBytesSent());

            synchronized (ddSketch) {
                ddSketch.accept(logRecord.bodyBytesSent());
            }
        });

        final int TOP_IP_COUNT = 5;
        Map<String, Integer> topIPs = ipCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(TOP_IP_COUNT)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                (a, b) -> b, LinkedHashMap::new));

        final int TOP_USER_AGENT_COUNT = 3;
        Map<String, Integer> topUserAgents = userAgentCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(TOP_USER_AGENT_COUNT)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                (a, b) -> b, LinkedHashMap::new));

        final int TOP_RESOURCE_COUNT = 10;
        Map<String, Integer> topResources = resourceCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(TOP_RESOURCE_COUNT)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                (a, b) -> b, LinkedHashMap::new));

        double averageResponseSize = totalRequests.get() > 0 ? totalResponseSize.get() / totalRequests.get() : 0.0;
        double percentile95;
        if (totalRequests.get() != 0) {
            percentile95 = ddSketch.getValueAtQuantile(0.95);
        } else {
            percentile95 = 0.0;
        }
        return new LogReport(
            totalRequests.get(),
            topResources,
            statusCounts,
            averageResponseSize,
            percentile95,
            topIPs,
            topUserAgents
        );
    }
}

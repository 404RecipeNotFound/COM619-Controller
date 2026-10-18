package org.example.com619.com619controller.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class TestMetric {
    private final Counter counter;

    public TestMetric(MeterRegistry registry) {


        this.counter = Counter.builder("test.metrics").description("Test to see how metrics work with graphite").register(registry);
    }

    public void handleMessage() {
        this.counter.increment();}
}

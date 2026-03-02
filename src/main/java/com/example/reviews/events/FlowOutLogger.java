package com.example.reviews.events;

import com.example.reviews.state.ApprovalCorrelationStore;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@ApplicationScoped
public class FlowOutLogger {

  @Inject ObjectMapper mapper;

  @Inject ApprovalCorrelationStore store;

  @Incoming("flow-out-logger")
  public void onEvent(byte[] payload) {
    try {
      JsonNode root = mapper.readTree(payload);
      String type = root.path("type").asText();
      JsonNode data = root.path("data");

      Log.infof("[flow-out] type=%s data=%s", type, data);

      if ("com.example.review.approval.requested".equals(type)) {
        String reviewId = data.path("reviewId").asText();
        String instanceId =
            root.path("flowinstanceid").asText(null);
        if (instanceId == null || instanceId.isBlank()) {
          instanceId = root.path("XFlowInstanceId").asText(null);
        }
        if (instanceId != null && !instanceId.isBlank()) {
          store.put(reviewId, instanceId);
          Log.infof("[correlation] reviewId=%s -> instanceId=%s", reviewId, instanceId);
        }
      }
    } catch (Exception e) {
      Log.errorf("Failed to parse flow-out event: " + e.getMessage());
    }
  }
}

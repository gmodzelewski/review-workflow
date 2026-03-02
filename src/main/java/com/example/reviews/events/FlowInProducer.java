package com.example.reviews.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.UUID;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

@ApplicationScoped
public class FlowInProducer {

  @Inject ObjectMapper mapper;

  @Inject
  @Channel("flow-in-producer")
  Emitter<byte[]> emitter;

  public void send(CloudEventEnvelope event) {
    try {
      emitter.send(mapper.writeValueAsBytes(event));
    } catch (Exception e) {
      throw new IllegalStateException("Failed to serialize CloudEvent", e);
    }
  }

  public CloudEventEnvelope newEvent(String type, Object data) {
    return CloudEventEnvelope.of(UUID.randomUUID().toString(), "/review-workflow", type, data);
  }
}

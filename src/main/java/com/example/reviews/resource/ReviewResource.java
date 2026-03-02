package com.example.reviews.resource;

import com.example.reviews.events.CloudEventEnvelope;
import com.example.reviews.events.FlowInProducer;
import com.example.reviews.flow.ReviewTriageWorkflow;
import com.example.reviews.model.ApprovalDecision;
import com.example.reviews.model.Review;
import com.example.reviews.state.ApprovalCorrelationStore;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/reviews")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ReviewResource {

  @Inject FlowInProducer flowIn;

  @Inject ApprovalCorrelationStore store;

  @Inject ReviewTriageWorkflow reviewTriageFlow;

  @POST
  public Response submit(Review review) {
    Map<String, Object> input =
        Map.of(
            "reviewId", review.reviewId(),
            "productId", review.productId(),
            "rating", review.rating(),
            "text", review.text() != null ? review.text() : "");

    reviewTriageFlow
        .startInstance(input)
        .subscribe()
        .with(
            w -> Log.infof("Workflow started for review %s", review.reviewId()),
            f -> Log.errorf(f, "Workflow failed for review %s", review.reviewId()));

    return Response.accepted(Map.of("status", "submitted", "reviewId", review.reviewId())).build();
  }

  @POST
  @Path("/{reviewId}/approval")
  public Response approve(@PathParam("reviewId") String reviewId, ApprovalDecision decision) {
    String instanceId = store.getInstanceId(reviewId);
    if (instanceId == null) {
      return Response.status(409)
          .entity(Map.of("error", "No pending approval found for reviewId", "reviewId", reviewId))
          .build();
    }

    CloudEventEnvelope evt =
        flowIn
            .newEvent("com.example.review.approval.done", decision)
            .withExtensions(Map.of("flowinstanceid", instanceId));

    flowIn.send(evt);

    return Response.ok(
            Map.of(
                "status", "approval-sent",
                "reviewId", reviewId,
                "instanceId", instanceId))
        .build();
  }
}

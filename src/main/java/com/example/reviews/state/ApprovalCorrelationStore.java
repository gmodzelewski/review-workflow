package com.example.reviews.state;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class ApprovalCorrelationStore {

  private final Map<String, String> reviewToInstance = new ConcurrentHashMap<>();
  private final Map<String, Map<String, Object>> stashedStateByReview = new ConcurrentHashMap<>();

  public void put(String reviewId, String instanceId) {
    reviewToInstance.put(reviewId, instanceId);
  }

  public String getInstanceId(String reviewId) {
    return reviewToInstance.get(reviewId);
  }

  public void putState(String reviewId, Map<String, Object> state) {
    stashedStateByReview.put(reviewId, state);
  }

  public Map<String, Object> getState(String reviewId) {
    return stashedStateByReview.get(reviewId);
  }

  public void removeState(String reviewId) {
    stashedStateByReview.remove(reviewId);
  }
}

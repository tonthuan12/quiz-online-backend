package com.quizserver.entities;

public class GenerateRequest {
    private String topic;
    private Integer count;

    // getters/setters
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
}

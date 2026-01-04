package com.example.savingcircle.organizer;

import java.util.Date;

public class CircleModel {
    private String circleId;
    private String circleName;
    private String organizerId;
    private int totalValue;
    private int contributionAmount;
    private int maxMembers;
    private int currentMembers;
    private int currentCycle;
    private int duration;
    private String status;
    private Date startDate;
    private Date createdAt;

    public CircleModel() {}

    // Getters
    public String getCircleId() { return circleId; }
    public String getCircleName() { return circleName; }
    public String getOrganizerId() { return organizerId; }
    public int getTotalValue() { return totalValue; }
    public int getContributionAmount() { return contributionAmount; }
    public int getMaxMembers() { return maxMembers; }
    public int getCurrentMembers() { return currentMembers; }
    public int getCurrentCycle() { return currentCycle; }
    public int getDuration() { return duration; }
    public String getStatus() { return status; }
    public Date getStartDate() { return startDate; }
    public Date getCreatedAt() { return createdAt; }

    // Setters
    public void setCircleId(String circleId) { this.circleId = circleId; }
    public void setCircleName(String circleName) { this.circleName = circleName; }
    public void setOrganizerId(String organizerId) { this.organizerId = organizerId; }
    public void setTotalValue(int totalValue) { this.totalValue = totalValue; }
    public void setContributionAmount(int contributionAmount) { this.contributionAmount = contributionAmount; }
    public void setMaxMembers(int maxMembers) { this.maxMembers = maxMembers; }
    public void setCurrentMembers(int currentMembers) { this.currentMembers = currentMembers; }
    public void setCurrentCycle(int currentCycle) { this.currentCycle = currentCycle; }
    public void setDuration(int duration) { this.duration = duration; }
    public void setStatus(String status) { this.status = status; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
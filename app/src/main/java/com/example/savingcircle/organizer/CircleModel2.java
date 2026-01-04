package com.example.savingcircle.organizer;

import java.util.Date;

public class CircleModel2 {
    private String circleId;
    private String circleName;
    private String organizerId;
    private int totalAmount;
    private int contributionAmount;
    private int numberOfMembers;
    private int currentMembers;
    private int duration;
    private String frequency;
    private String status; // "pending", "active", "completed"
    private Date startDate;
    private Date createdAt;

    public CircleModel2() {
        // Required empty constructor for Firestore
    }

    // Getters and Setters
    public String getCircleId() {
        return circleId;
    }

    public void setCircleId(String circleId) {
        this.circleId = circleId;
    }

    public String getCircleName() {
        return circleName;
    }

    public void setCircleName(String circleName) {
        this.circleName = circleName;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(String organizerId) {
        this.organizerId = organizerId;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(int totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getContributionAmount() {
        return contributionAmount;
    }

    public void setContributionAmount(int contributionAmount) {
        this.contributionAmount = contributionAmount;
    }

    public int getNumberOfMembers() {
        return numberOfMembers;
    }

    public void setNumberOfMembers(int numberOfMembers) {
        this.numberOfMembers = numberOfMembers;
    }

    public int getCurrentMembers() {
        return currentMembers;
    }

    public void setCurrentMembers(int currentMembers) {
        this.currentMembers = currentMembers;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    // Helper method to check if circle is ready to start
    public boolean isReadyToStart() {
        return "pending".equals(status) && currentMembers == numberOfMembers;
    }

    // Helper method to get progress percentage
    public int getMemberProgress() {
        if (numberOfMembers == 0) return 0;
        return (currentMembers * 100) / numberOfMembers;
    }
}
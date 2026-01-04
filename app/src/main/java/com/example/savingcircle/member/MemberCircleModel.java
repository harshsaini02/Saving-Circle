package com.example.savingcircle.member;

import java.util.Date;

public class MemberCircleModel {

    private String circleId;
    private String circleName;
    private int totalAmount;
    private int contributionAmount;
    private int numberOfMembers;
    private int duration;
    private String frequency;
    private String status; // pending, active, completed
    private Date startDate;

    // Member-specific fields
    private int myRoundNumber;
    private String paymentStatus; // paid, pending, overdue
    private Date nextPaymentDate;
    private boolean hasReceivedPayout;

    // Constructors
    public MemberCircleModel() {
    }

    public MemberCircleModel(String circleId, String circleName) {
        this.circleId = circleId;
        this.circleName = circleName;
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

    public int getMyRoundNumber() {
        return myRoundNumber;
    }

    public void setMyRoundNumber(int myRoundNumber) {
        this.myRoundNumber = myRoundNumber;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Date getNextPaymentDate() {
        return nextPaymentDate;
    }

    public void setNextPaymentDate(Date nextPaymentDate) {
        this.nextPaymentDate = nextPaymentDate;
    }

    public boolean isHasReceivedPayout() {
        return hasReceivedPayout;
    }

    public void setHasReceivedPayout(boolean hasReceivedPayout) {
        this.hasReceivedPayout = hasReceivedPayout;
    }

    // Utility methods
    public String getStatusBadgeColor() {
        if (status == null) return "#808080"; // Gray

        switch (status.toLowerCase()) {
            case "active":
                return "#4CAF50"; // Green
            case "pending":
                return "#FFC107"; // Yellow
            case "completed":
                return "#2196F3"; // Blue
            default:
                return "#808080"; // Gray
        }
    }

    public String getFormattedStatus() {
        if (status == null) return "Unknown";
        return status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
    }
}
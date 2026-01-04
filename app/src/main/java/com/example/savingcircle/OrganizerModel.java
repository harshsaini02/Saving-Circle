package com.example.savingcircle;

import com.google.firebase.Timestamp;

import java.util.Date;

public class OrganizerModel {
    private String userId;
    private String role;
    private String fullName;
    private String email;
    private String mobile;
    private String businessName;
    private String password;
    private String subscriptionPlan;
    private String subscriptionStatus;
    private Date subscriptionStartDate;
    private Date subscriptionEndDate;
    private int subscriptionAmount;
    private int circlesCreated;
    private int circlesLimit;
    private int membersPerCircleLimit;
    private String status;
    private String createdBy;
    private Date createdAt;

    // Empty constructor required for Firestore
    public OrganizerModel() {}

    // Getters
    public String getUserId() { return userId; }
    public String getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getMobile() { return mobile; }
    public String getBusinessName() { return businessName; }
    public String getPassword() { return password; }
    public String getSubscriptionPlan() { return subscriptionPlan; }
    public String getSubscriptionStatus() { return subscriptionStatus; }
    public Date getSubscriptionStartDate() { return subscriptionStartDate; }
    public Date getSubscriptionEndDate() { return subscriptionEndDate; }
    public int getSubscriptionAmount() { return subscriptionAmount; }
    public int getCirclesCreated() { return circlesCreated; }
    public int getCirclesLimit() { return circlesLimit; }
    public int getMembersPerCircleLimit() { return membersPerCircleLimit; }
    public String getStatus() { return status; }
    public String getCreatedBy() { return createdBy; }
    public Date getCreatedAt() { return createdAt; }

    // Setters
    public void setUserId(String userId) { this.userId = userId; }
    public void setRole(String role) { this.role = role; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public void setPassword(String password) { this.password = password; }
    public void setSubscriptionPlan(String subscriptionPlan) { this.subscriptionPlan = subscriptionPlan; }
    public void setSubscriptionStatus(String subscriptionStatus) { this.subscriptionStatus = subscriptionStatus; }
    public void setSubscriptionStartDate(Date subscriptionStartDate) { this.subscriptionStartDate = subscriptionStartDate; }
    public void setSubscriptionEndDate(Date subscriptionEndDate) { this.subscriptionEndDate = subscriptionEndDate; }
    public void setSubscriptionAmount(int subscriptionAmount) { this.subscriptionAmount = subscriptionAmount; }
    public void setCirclesCreated(int circlesCreated) { this.circlesCreated = circlesCreated; }
    public void setCirclesLimit(int circlesLimit) { this.circlesLimit = circlesLimit; }
    public void setMembersPerCircleLimit(int membersPerCircleLimit) { this.membersPerCircleLimit = membersPerCircleLimit; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
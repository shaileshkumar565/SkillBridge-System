package com.skillbridge.model;

import java.sql.Timestamp;

/**
 * ExchangeRequest entity representing a peer learning/teaching request in exchange_requests.
 */
public class ExchangeRequest {

    private int requestId;
    private int requesterId;
    private int receiverId;
    private int skillId;
    private String message;
    private String status; // PENDING, ACCEPTED, REJECTED
    private Timestamp createdAt;

    // Joined display fields
    private String requesterName;
    private String requesterCourse;
    private int requesterSemester;
    private String requesterEmail;

    private String receiverName;
    private String receiverCourse;
    private int receiverSemester;
    private String receiverEmail;

    private String skillName;
    private String skillType;

    public ExchangeRequest() {
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(int requesterId) {
        this.requesterId = requesterId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getRequesterCourse() {
        return requesterCourse;
    }

    public void setRequesterCourse(String requesterCourse) {
        this.requesterCourse = requesterCourse;
    }

    public int getRequesterSemester() {
        return requesterSemester;
    }

    public void setRequesterSemester(int requesterSemester) {
        this.requesterSemester = requesterSemester;
    }

    public String getRequesterEmail() {
        return requesterEmail;
    }

    public void setRequesterEmail(String requesterEmail) {
        this.requesterEmail = requesterEmail;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverCourse() {
        return receiverCourse;
    }

    public void setReceiverCourse(String receiverCourse) {
        this.receiverCourse = receiverCourse;
    }

    public int getReceiverSemester() {
        return receiverSemester;
    }

    public void setReceiverSemester(int receiverSemester) {
        this.receiverSemester = receiverSemester;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public void setReceiverEmail(String receiverEmail) {
        this.receiverEmail = receiverEmail;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getSkillType() {
        return skillType;
    }

    public void setSkillType(String skillType) {
        this.skillType = skillType;
    }
}

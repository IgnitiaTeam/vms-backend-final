//package com.vms_backend.vms_backend.entity;
//
//import jakarta.persistence.*;
//import java.time.LocalDate;
//import java.time.LocalTime;
//
//@Entity
//@Table(name = "visitor_meetings")
//public class VisitorMeeting {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name = "meetingid")
//    private Integer meetingId;
//
//    @Column(name = "mobileno", length = 10, nullable = false)
//    private String mobileNo;
//
//    @Column(name = "hostid", length = 10, nullable = false)
//    private String hostId;
//
//    @Column(name = "requestedmeetingdate")
//    private LocalDate requestedMeetingDate;
//
//    @Column(name = "requestedmeetingtime")
//    private LocalTime requestedMeetingTime;
//
//    @Column(name = "acceptflag", length = 1)
//    private String acceptFlag = "N";
//
//    @Column(name = "approvedmeetingdate")
//    private LocalDate approvedMeetingDate;
//
//    @Column(name = "approvedmeetingtime")
//    private LocalTime approvedMeetingTime;
//
//    @Column(name = "entrytime")
//    private LocalTime entryTime;
//
//    @Column(name = "exittime")
//    private LocalTime exitTime;
//
//    @Column(name = "timechangeapproval")
//    private LocalTime timeChangeApproval;
//    
//    @Column(name = "passno", length = 30, unique = true)
//    private String passNo;
//
//    // getters & setters
//    public Integer getMeetingId() { return meetingId; }
//    public void setMeetingId(Integer meetingId) { this.meetingId = meetingId; }
//    public String getMobileNo() { return mobileNo; }
//    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
//    public String getHostId() { return hostId; }
//    public void setHostId(String hostId) { this.hostId = hostId; }
//    public LocalDate getRequestedMeetingDate() { return requestedMeetingDate; }
//    public void setRequestedMeetingDate(LocalDate d) { this.requestedMeetingDate = d; }
//    public LocalTime getRequestedMeetingTime() { return requestedMeetingTime; }
//    public void setRequestedMeetingTime(LocalTime t) { this.requestedMeetingTime = t; }
//    public String getAcceptFlag() { return acceptFlag; }
//    public void setAcceptFlag(String acceptFlag) { this.acceptFlag = acceptFlag; }
//    public LocalDate getApprovedMeetingDate() { return approvedMeetingDate; }
//    public void setApprovedMeetingDate(LocalDate d) { this.approvedMeetingDate = d; }
//    public LocalTime getApprovedMeetingTime() { return approvedMeetingTime; }
//    public void setApprovedMeetingTime(LocalTime t) { this.approvedMeetingTime = t; }
//    public LocalTime getEntryTime() { return entryTime; }
//    public void setEntryTime(LocalTime entryTime) { this.entryTime = entryTime; }
//    public LocalTime getExitTime() { return exitTime; }
//    public void setExitTime(LocalTime exitTime) { this.exitTime = exitTime; }
//    public LocalTime getTimeChangeApproval() { return timeChangeApproval; }
//    public void setTimeChangeApproval(LocalTime t) { this.timeChangeApproval = t; }
//    public String getPassNo() {
//        return passNo;
//    }
//
//    public void setPassNo(String passNo) {
//        this.passNo = passNo;
//    }
//}

package com.vms_backend.vms_backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "visitor_meetings")
public class VisitorMeeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "meetingid")
    private Integer meetingId;
    @Column(name = "employee_meeting_id")
    private Long employeeMeetingId;

    // =========================
    // Participant Details
    // =========================

    @Column(name = "participant_id")
    private Long participantId;

    @Column(name = "mobileno", length = 10, nullable = false)
    private String mobileNo;

    @Column(name = "participant_name", length = 100)
    private String participantName;

    @Column(name = "participant_email", length = 100)
    private String participantEmail;

    @Column(name = "participant_organisation", length = 50)
    private String participantOrganisation;

    @Column(name = "photo")
    private String photo;

    // =========================
    // Host Details
    // =========================

    @Column(name = "hostid", length = 10, nullable = false)
    private String hostId;

    // =========================
    // Meeting Details
    // =========================

    @Column(name = "requestedmeetingdate")
    private LocalDate requestedMeetingDate;

    @Column(name = "requestedmeetingtime")
    private LocalTime requestedMeetingTime;

    @Column(name = "acceptflag", length = 1)
    private String acceptFlag = "N";

    @Column(name = "approvedmeetingdate")
    private LocalDate approvedMeetingDate;

    @Column(name = "approvedmeetingtime")
    private LocalTime approvedMeetingTime;

    @Column(name = "entrytime")
    private LocalTime entryTime;

    @Column(name = "exittime")
    private LocalTime exitTime;

    @Column(name = "timechangeapproval")
    private LocalTime timeChangeApproval;

    // =========================
    // Participant Response
    // =========================

    @Column(name = "acceptance_status", length = 20)
    private String acceptanceStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ParticipantStatus status;

    @Column(name = "approval_token", length = 100)
    private String approvalToken;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    // =========================
    // Pass
    // =========================

    @Column(name = "passno", length = 30, unique = true)
    private String passNo;


    // =========================
    // Getters / Setters
    // =========================

    public Integer getMeetingId() {
        return meetingId;
    }

    public void setMeetingId(Integer meetingId) {
        this.meetingId = meetingId;
    }

    public Long getParticipantId() {
        return participantId;
    }

    public void setParticipantId(Long participantId) {
        this.participantId = participantId;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getParticipantName() {
        return participantName;
    }

    public void setParticipantName(String participantName) {
        this.participantName = participantName;
    }

    public String getParticipantEmail() {
        return participantEmail;
    }

    public void setParticipantEmail(String participantEmail) {
        this.participantEmail = participantEmail;
    }

    public String getParticipantOrganisation() {
        return participantOrganisation;
    }

    public void setParticipantOrganisation(String participantOrganisation) {
        this.participantOrganisation = participantOrganisation;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getHostId() {
        return hostId;
    }

    public void setHostId(String hostId) {
        this.hostId = hostId;
    }

    public LocalDate getRequestedMeetingDate() {
        return requestedMeetingDate;
    }

    public void setRequestedMeetingDate(LocalDate requestedMeetingDate) {
        this.requestedMeetingDate = requestedMeetingDate;
    }

    public LocalTime getRequestedMeetingTime() {
        return requestedMeetingTime;
    }

    public void setRequestedMeetingTime(LocalTime requestedMeetingTime) {
        this.requestedMeetingTime = requestedMeetingTime;
    }

    public String getAcceptFlag() {
        return acceptFlag;
    }

    public void setAcceptFlag(String acceptFlag) {
        this.acceptFlag = acceptFlag;
    }

    public LocalDate getApprovedMeetingDate() {
        return approvedMeetingDate;
    }

    public void setApprovedMeetingDate(LocalDate approvedMeetingDate) {
        this.approvedMeetingDate = approvedMeetingDate;
    }

    public LocalTime getApprovedMeetingTime() {
        return approvedMeetingTime;
    }

    public void setApprovedMeetingTime(LocalTime approvedMeetingTime) {
        this.approvedMeetingTime = approvedMeetingTime;
    }

    public LocalTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalTime exitTime) {
        this.exitTime = exitTime;
    }

    public LocalTime getTimeChangeApproval() {
        return timeChangeApproval;
    }

    public void setTimeChangeApproval(LocalTime timeChangeApproval) {
        this.timeChangeApproval = timeChangeApproval;
    }

    public String getAcceptanceStatus() {
        return acceptanceStatus;
    }

    public void setAcceptanceStatus(String acceptanceStatus) {
        this.acceptanceStatus = acceptanceStatus;
    }

    public ParticipantStatus getStatus() {
        return status;
    }

    public void setStatus(ParticipantStatus status) {
        this.status = status;
    }

    public String getApprovalToken() {
        return approvalToken;
    }

    public void setApprovalToken(String approvalToken) {
        this.approvalToken = approvalToken;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }

    public String getPassNo() {
        return passNo;
    }

    public void setPassNo(String passNo) {
        this.passNo = passNo;
    }
    public Long getEmployeeMeetingId() {
        return employeeMeetingId;
    }

    public void setEmployeeMeetingId(Long employeeMeetingId) {
        this.employeeMeetingId = employeeMeetingId;
    }
}
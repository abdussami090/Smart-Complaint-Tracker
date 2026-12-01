package com.tracker.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "category")
    private String category;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "priority")
    private String priority;

    @Column(name = "status")
    private String status = "Pending";

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "lodged_date")
    private Date lodgedDate = new Date();

    @Column(name = "resolution_remarks")
    private String resolutionRemarks = "Awaiting review";

    @Column(name = "lodged_by")
    private String lodgedBy;

    public Complaint() {}

    public Complaint(String title, String category, String description, String priority, String lodgedBy) {
        this.title = title;
        this.category = category;
        this.description = description;
        this.priority = priority;
        this.status = "Pending";
        this.lodgedDate = new Date();
        this.resolutionRemarks = "Awaiting review";
        this.lodgedBy = lodgedBy;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getLodgedDate() { return lodgedDate; }
    public void setLodgedDate(Date lodgedDate) { this.lodgedDate = lodgedDate; }

    public String getResolutionRemarks() { return resolutionRemarks; }
    public void setResolutionRemarks(String resolutionRemarks) { this.resolutionRemarks = resolutionRemarks; }

    public String getLodgedBy() { return lodgedBy; }
    public void setLodgedBy(String lodgedBy) { this.lodgedBy = lodgedBy; }
}
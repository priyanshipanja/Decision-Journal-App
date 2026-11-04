package com.priyanshi.mad_project_priyanshi.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "decisions")
public class Decision {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public String category;
    public long createdAt;
    public long reviewDate;

    // Prediction (saved when the decision is made)
    public int expectedScore;
    public int confidence;
    public int estimatedDays;
    public String preMortem;

    // Result (filled in at review time)
    public Integer actualScore;
    public Integer actualDays;
    public String lesson;
    public Long reviewedAt;
}
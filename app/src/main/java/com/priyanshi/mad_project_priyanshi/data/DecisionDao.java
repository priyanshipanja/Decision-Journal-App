package com.priyanshi.mad_project_priyanshi.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface DecisionDao {

    @Insert
    long insert(Decision decision);

    @Update
    void update(Decision decision);

    @Query("SELECT * FROM decisions WHERE reviewedAt IS NULL ORDER BY reviewDate ASC")
    List<Decision> getPending();

    @Query("SELECT * FROM decisions WHERE reviewedAt IS NOT NULL ORDER BY reviewedAt DESC")
    List<Decision> getReviewed();

    @Query("SELECT * FROM decisions WHERE id = :id")
    Decision getById(long id);
}
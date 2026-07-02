package com.sms.model;

import java.util.List;
import java.util.ArrayList;

public class WorkoutPlan {
    private int id;
    private String name;
    private String description;
    private String difficulty;
    private List<Exercise> exercises = new ArrayList<>();

    public WorkoutPlan() {}

    public WorkoutPlan(String name, String description, String difficulty) {
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
    }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public String getName()                 { return name; }
    public void setName(String v)           { name = v; }
    public String getDescription()          { return description; }
    public void setDescription(String v)    { description = v; }
    public String getDifficulty()           { return difficulty; }
    public void setDifficulty(String v)     { difficulty = v; }
    public List<Exercise> getExercises()    { return exercises; }
    public void setExercises(List<Exercise> v) { exercises = v; }

    @Override public String toString() { return name; }
}

package com.sms.model;

public class Exercise {
    private int id;
    private int planId;
    private int weekDay;       // 1=Mon ... 7=Sun
    private String exerciseName;
    private int sets;
    private String reps;
    private int restSeconds;
    private String difficulty;
    private String notes;

    public Exercise() {}

    public int getId()                   { return id; }
    public void setId(int v)             { id = v; }
    public int getPlanId()               { return planId; }
    public void setPlanId(int v)         { planId = v; }
    public int getWeekDay()              { return weekDay; }
    public void setWeekDay(int v)        { weekDay = v; }
    public String getExerciseName()      { return exerciseName; }
    public void setExerciseName(String v){ exerciseName = v; }
    public int getSets()                 { return sets; }
    public void setSets(int v)           { sets = v; }
    public String getReps()              { return reps; }
    public void setReps(String v)        { reps = v; }
    public int getRestSeconds()          { return restSeconds; }
    public void setRestSeconds(int v)    { restSeconds = v; }
    public String getDifficulty()        { return difficulty; }
    public void setDifficulty(String v)  { difficulty = v; }
    public String getNotes()             { return notes; }
    public void setNotes(String v)       { notes = v; }

    public static String dayName(int day) {
        return switch(day) {
            case 1 -> "Monday";
            case 2 -> "Tuesday";
            case 3 -> "Wednesday";
            case 4 -> "Thursday";
            case 5 -> "Friday";
            case 6 -> "Saturday";
            case 7 -> "Sunday";
            default -> "Day " + day;
        };
    }

    public static String dayFocus(int day) {
        return switch(day) {
            case 1 -> "Chest + Triceps";
            case 2 -> "Back + Biceps";
            case 3 -> "Legs";
            case 4 -> "Shoulders";
            case 5 -> "Full Body";
            case 6 -> "Cardio + Core";
            case 7 -> "Stretching + Recovery";
            default -> "Training";
        };
    }
}

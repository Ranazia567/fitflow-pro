package com.sms.db;

import java.sql.*;

public final class MotivationSeedData {

    private MotivationSeedData() {}

    private static final String[][] QUOTES = {
        {"Every workout counts. Show up for yourself today.","Daily Motivation"},
        {"Small steps every day lead to big transformations.","Daily Motivation"},
        {"Your only competition is who you were yesterday.","Daily Motivation"},
        {"Consistency beats intensity when building lasting habits.","Daily Motivation"},
        {"Make yourself proud one rep at a time.","Daily Motivation"},
        {"Progress is progress, no matter how small.","Daily Motivation"},
        {"You are stronger than your excuses.","Daily Motivation"},
        {"Discipline is choosing between what you want now and what you want most.","Daily Motivation"},
        {"The hardest part is starting. You already did that.","Daily Motivation"},
        {"Believe in the process even when results are slow.","Daily Motivation"},
        {"Your future self will thank you for today effort.","Daily Motivation"},
        {"One more day. One more chance to improve.","Daily Motivation"},
        {"Success is built in the quiet hours of dedication.","Daily Motivation"},
        {"You do not have to be extreme, just consistent.","Daily Motivation"},
        {"Energy flows where focus goes. Train with intention.","Daily Motivation"},
        {"Every champion was once a beginner who refused to quit.","Daily Motivation"},
        {"Turn your cant into can and your dreams into plans.","Daily Motivation"},
        {"The body achieves what the mind believes.","Daily Motivation"},
        {"Do something today that your future self will respect.","Daily Motivation"},
        {"Motivation gets you started. Habit keeps you going.","Daily Motivation"},
        {"You are one workout away from a better mood.","Daily Motivation"},
        {"Train like you mean it. Rest like you earned it.","Daily Motivation"},
        {"Be stronger than your strongest excuse.","Daily Motivation"},
        {"Your health is an investment, not an expense.","Daily Motivation"},
        {"Win the morning, win the day. Start strong.","Daily Motivation"},
        {"Strength does not come from what you can do. It comes from overcoming what you thought you could not.","Fitness Quote"},
        {"The only bad workout is the one that did not happen.","Fitness Quote"},
        {"Sweat is fat crying. Keep going.","Fitness Quote"},
        {"Pain is temporary. Quitting lasts forever.","Fitness Quote"},
        {"Train insane or remain the same.","Fitness Quote"},
        {"Your body can stand almost anything. It is your mind you have to convince.","Fitness Quote"},
        {"Fall seven times, stand up eight.","Fitness Quote"},
        {"Do not stop when you are tired. Stop when you are done.","Fitness Quote"},
        {"Excuses burn zero calories.","Fitness Quote"},
        {"Results happen over time, not overnight.","Fitness Quote"},
        {"Push yourself because no one else is going to do it for you.","Fitness Quote"},
        {"The difference between try and triumph is a little umph.","Fitness Quote"},
        {"Be stronger than your excuses and more committed than your comfort.","Fitness Quote"},
        {"Success starts with self-discipline.","Fitness Quote"},
        {"The pain you feel today will be the strength you feel tomorrow.","Fitness Quote"},
        {"Lift heavy. Live light. Stay humble.","Fitness Quote"},
        {"Strong is not just physical. It is a mindset.","Fitness Quote"},
        {"You did not come this far to only come this far.","Fitness Quote"},
        {"Make sweat your best accessory.","Fitness Quote"},
        {"Fitness is not about being better than someone else. It is about being better than you used to be.","Fitness Quote"},
        {"No pain, no gain is outdated. Smart pain, sustainable gain is the goal.","Fitness Quote"},
        {"Your muscles do not know weekends. Neither should your commitment.","Fitness Quote"},
        {"Greatness is earned in the gym and proven in life.","Fitness Quote"},
        {"When you feel like quitting, remember why you started.","Fitness Quote"},
        {"Champions train. Losers complain.","Fitness Quote"},
        {"Drink water before coffee. Hydration fuels performance.","Healthy Habit"},
        {"Sleep 7-8 hours. Recovery is where muscles grow.","Healthy Habit"},
        {"Walk 8000 steps daily for heart health and mental clarity.","Healthy Habit"},
        {"Meal prep once, eat well all week.","Healthy Habit"},
        {"Stretch for 10 minutes after every workout.","Healthy Habit"},
        {"Replace one sugary drink with water each day.","Healthy Habit"},
        {"Eat protein at every meal to stay full and recover.","Healthy Habit"},
        {"Put your phone away 30 minutes before bed.","Healthy Habit"},
        {"Take the stairs when you can. Movement adds up.","Healthy Habit"},
        {"Plan workouts like important meetings.","Healthy Habit"},
        {"Keep healthy snacks visible. Out of sight, out of mind works both ways.","Healthy Habit"},
        {"Stand up every hour if you sit for work.","Healthy Habit"},
        {"Track your progress weekly, not obsessively daily.","Healthy Habit"},
        {"Celebrate non-scale victories like better sleep and mood.","Healthy Habit"},
        {"Brush teeth after dinner to reduce late-night snacking.","Healthy Habit"},
        {"Pack your gym bag the night before.","Healthy Habit"},
        {"Practice deep breathing for 5 minutes daily.","Healthy Habit"},
        {"Limit screen time during meals to eat mindfully.","Healthy Habit"},
        {"Set a consistent wake-up time even on weekends.","Healthy Habit"},
        {"Journal one win each day to build confidence.","Healthy Habit"},
        {"Warm up 5-10 minutes before lifting to prevent injury.","Workout Tip"},
        {"Focus on form before adding weight.","Workout Tip"},
        {"Control the eccentric phase for better muscle growth.","Workout Tip"},
        {"Rest 60-90 seconds between hypertrophy sets.","Workout Tip"},
        {"Compound movements first, isolation exercises second.","Workout Tip"},
        {"Track your lifts to ensure progressive overload.","Workout Tip"},
        {"Do not skip leg day. Balance builds a strong foundation.","Workout Tip"},
        {"Use full range of motion unless mobility limits you.","Workout Tip"},
        {"Deload every 4-6 weeks to prevent burnout.","Workout Tip"},
        {"Breathe out on exertion. Never hold your breath under load.","Workout Tip"},
        {"Keep core braced during heavy lifts.","Workout Tip"},
        {"Alternate push and pull days for recovery.","Workout Tip"},
        {"Finish workouts with mobility work.","Workout Tip"},
        {"Use tempo training to break plateaus.","Workout Tip"},
        {"Listen to your body. Soreness is okay. Sharp pain is not.","Workout Tip"},
        {"Build your plate: protein, vegetables, smart carbs, healthy fats.","Nutrition Tip"},
        {"Eat the rainbow. Colorful vegetables mean diverse nutrients.","Nutrition Tip"},
        {"Do not fear carbs around training. They fuel performance.","Nutrition Tip"},
        {"Halal lean protein at every meal supports muscle repair.","Nutrition Tip"},
        {"Healthy fats from olive oil, nuts, and fish support hormones.","Nutrition Tip"},
        {"Fiber keeps you full and supports digestion. Aim for 25g+ daily.","Nutrition Tip"},
        {"Pre-workout: light carbs and protein 60-90 minutes before training.","Nutrition Tip"},
        {"Post-workout: protein within 2 hours aids recovery.","Nutrition Tip"},
        {"Read labels. Sugar hides in sauces and drinks.","Nutrition Tip"},
        {"Cook at home more often. You control ingredients and portions.","Nutrition Tip"},
        {"Dates and bananas are excellent pre-workout halal energy sources.","Nutrition Tip"},
        {"Batch cook rice and lentils for easy halal meal prep.","Nutrition Tip"},
        {"Stay hydrated. Thirst is often mistaken for hunger.","Nutrition Tip"},
        {"Portion nuts carefully. They are healthy but calorie dense.","Nutrition Tip"},
        {"Balance indulgence with consistency, not restriction with guilt.","Nutrition Tip"},
    };

    public static void seedIfNeeded(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM motivation_quotes");
            if (rs.next() && rs.getInt(1) >= 100) return;
        }
        String sql = "INSERT INTO motivation_quotes (text, category) VALUES (?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] q : QUOTES) {
                ps.setString(1, q[0]); ps.setString(2, q[1]); ps.executeUpdate();
            }
        }
    }
}
quotes = []

def q(text, cat):
    quotes.append((text, cat))

for t in [
'Every workout counts. Show up for yourself today.','Small steps every day lead to big transformations.',
'Your only competition is who you were yesterday.','Consistency beats intensity when building lasting habits.',
'Make yourself proud one rep at a time.','Progress is progress, no matter how small.',
'You are stronger than your excuses.','Discipline is choosing between what you want now and what you want most.',
'The hardest part is starting. You already did that.','Believe in the process even when results are slow.',
'Your future self will thank you for today effort.','One more day. One more chance to improve.',
'Success is built in the quiet hours of dedication.','You do not have to be extreme, just consistent.',
'Energy flows where focus goes. Train with intention.','Every champion was once a beginner who refused to quit.',
'Turn your cant into can and your dreams into plans.','The body achieves what the mind believes.',
'Do something today that your future self will respect.','Motivation gets you started. Habit keeps you going.',
'You are one workout away from a better mood.','Train like you mean it. Rest like you earned it.',
'Be stronger than your strongest excuse.','Your health is an investment, not an expense.',
'Win the morning, win the day. Start strong.',
]: q(t, 'Daily Motivation')

for t in [
'Strength does not come from what you can do. It comes from overcoming what you thought you could not.',
'The only bad workout is the one that did not happen.','Sweat is fat crying. Keep going.',
'Pain is temporary. Quitting lasts forever.','Train insane or remain the same.',
'Your body can stand almost anything. It is your mind you have to convince.',
'Fall seven times, stand up eight.','Do not stop when you are tired. Stop when you are done.',
'Excuses burn zero calories.','Results happen over time, not overnight.',
'Push yourself because no one else is going to do it for you.',
'The difference between try and triumph is a little umph.',
'Be stronger than your excuses and more committed than your comfort.',
'Success starts with self-discipline.','The pain you feel today will be the strength you feel tomorrow.',
'Lift heavy. Live light. Stay humble.','Strong is not just physical. It is a mindset.',
'You did not come this far to only come this far.','Make sweat your best accessory.',
'Fitness is not about being better than someone else. It is about being better than you used to be.',
'No pain, no gain is outdated. Smart pain, sustainable gain is the goal.',
'Your muscles do not know weekends. Neither should your commitment.',
'Greatness is earned in the gym and proven in life.',
'When you feel like quitting, remember why you started.','Champions train. Losers complain.',
]: q(t, 'Fitness Quote')

for t in [
'Drink water before coffee. Hydration fuels performance.','Sleep 7-8 hours. Recovery is where muscles grow.',
'Walk 8000 steps daily for heart health and mental clarity.','Meal prep once, eat well all week.',
'Stretch for 10 minutes after every workout.','Replace one sugary drink with water each day.',
'Eat protein at every meal to stay full and recover.','Put your phone away 30 minutes before bed.',
'Take the stairs when you can. Movement adds up.','Plan workouts like important meetings.',
'Keep healthy snacks visible. Out of sight, out of mind works both ways.',
'Stand up every hour if you sit for work.','Track your progress weekly, not obsessively daily.',
'Celebrate non-scale victories like better sleep and mood.',
'Brush teeth after dinner to reduce late-night snacking.',
'Pack your gym bag the night before.','Practice deep breathing for 5 minutes daily.',
'Limit screen time during meals to eat mindfully.',
'Set a consistent wake-up time even on weekends.',
'Journal one win each day to build confidence.',
]: q(t, 'Healthy Habit')

for t in [
'Warm up 5-10 minutes before lifting to prevent injury.','Focus on form before adding weight.',
'Control the eccentric phase for better muscle growth.','Rest 60-90 seconds between hypertrophy sets.',
'Compound movements first, isolation exercises second.','Track your lifts to ensure progressive overload.',
'Do not skip leg day. Balance builds a strong foundation.',
'Use full range of motion unless mobility limits you.',
'Deload every 4-6 weeks to prevent burnout.',
'Breathe out on exertion. Never hold your breath under load.',
'Keep core braced during heavy lifts.','Alternate push and pull days for recovery.',
'Finish workouts with mobility work.','Use tempo training to break plateaus.',
'Listen to your body. Soreness is okay. Sharp pain is not.',
]: q(t, 'Workout Tip')

for t in [
'Build your plate: protein, vegetables, smart carbs, healthy fats.',
'Eat the rainbow. Colorful vegetables mean diverse nutrients.',
'Do not fear carbs around training. They fuel performance.',
'Halal lean protein at every meal supports muscle repair.',
'Healthy fats from olive oil, nuts, and fish support hormones.',
'Fiber keeps you full and supports digestion. Aim for 25g+ daily.',
'Pre-workout: light carbs and protein 60-90 minutes before training.',
'Post-workout: protein within 2 hours aids recovery.',
'Read labels. Sugar hides in sauces and drinks.',
'Cook at home more often. You control ingredients and portions.',
'Dates and bananas are excellent pre-workout halal energy sources.',
'Batch cook rice and lentils for easy halal meal prep.',
'Stay hydrated. Thirst is often mistaken for hunger.',
'Portion nuts carefully. They are healthy but calorie dense.',
'Balance indulgence with consistency, not restriction with guilt.',
]: q(t, 'Nutrition Tip')

def esc(s):
    return s.replace('\\', '\\\\').replace('"', '\\"')

out = ['package com.sms.db;', '', 'import java.sql.*;', '', 'public final class MotivationSeedData {',
       '', '    private MotivationSeedData() {}', '', '    private static final String[][] QUOTES = {']
for text, cat in quotes:
    out.append('        {"%s","%s"},' % (esc(text), esc(cat)))
out += ['    };', '', '    public static void seedIfNeeded(Connection conn) throws SQLException {',
        '        try (Statement st = conn.createStatement()) {',
        '            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM motivation_quotes");',
        '            if (rs.next() && rs.getInt(1) >= 100) return;',
        '        }',
        '        String sql = "INSERT INTO motivation_quotes (text, category) VALUES (?,?)";',
        '        try (PreparedStatement ps = conn.prepareStatement(sql)) {',
        '            for (String[] q : QUOTES) {',
        '                ps.setString(1, q[0]); ps.setString(2, q[1]); ps.executeUpdate();',
        '            }',
        '        }',
        '    }', '}']
open('../src/com/sms/db/MotivationSeedData.java', 'w', encoding='utf-8').write('\n'.join(out))
print(len(quotes))

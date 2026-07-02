package com.sms.service;

import com.sms.db.MemberDAO;
import com.sms.db.ProgressDAO;
import com.sms.model.Member;
import com.sms.model.Progress;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Business logic for progress tracking, goal calculations, and admin analytics.
 */
public class ProgressService {

    public record GoalProgress(
            double percent,
            String label,
            String detail,
            double startWeight,
            double currentWeight,
            double targetWeight
    ) {}

    public record PeriodStats(
            int recordCount,
            int workoutsCompleted,
            double weightChange,
            double avgBmi,
            double avgBodyFat
    ) {}

    public record AdminProgressStats(
            double avgGoalProgress,
            int weightLossMembers,
            int weightGainMembers,
            List<MemberImprovement> mostImproved,
            List<Progress> recentlyUpdated
    ) {}

    public record MemberImprovement(String memberName, int memberId, double improvementKg, String goal) {}

    private final ProgressDAO progressDAO = new ProgressDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    public GoalProgress calculateGoalProgress(Member member, Progress latest, Progress first) throws SQLException {
        if (member == null) {
            return new GoalProgress(0, "No Data", "Member not found", 0, 0, 0);
        }

        double current = latest != null && latest.getCurrentWeight() > 0
                ? latest.getCurrentWeight() : member.getCurrentWeight();
        double target = latest != null && latest.getTargetWeight() > 0
                ? latest.getTargetWeight() : member.getGoalWeight();
        double start = first != null && first.getCurrentWeight() > 0
                ? first.getCurrentWeight()
                : (member.getCurrentWeight() > 0 ? member.getCurrentWeight() : current);

        if (target <= 0) target = member.getGoalWeight() > 0 ? member.getGoalWeight() : current;
        if (start <= 0) start = current;

        String goal = member.getGoal() != null ? member.getGoal() : "Maintenance";
        double percent;
        String label;
        String detail;

        switch (goal) {
            case "Weight Loss" -> {
                double total = start - target;
                double done = start - current;
                percent = total > 0 ? clamp((done / total) * 100) : (current <= target ? 100 : 0);
                label = "Weight Loss";
                detail = String.format("%.1f kg lost of %.1f kg goal", Math.max(0, done), Math.max(0, total));
            }
            case "Weight Gain", "Muscle Gain" -> {
                double total = target - start;
                double done = current - start;
                percent = total > 0 ? clamp((done / total) * 100) : (current >= target ? 100 : 0);
                label = goal;
                detail = String.format("%.1f kg gained of %.1f kg goal", Math.max(0, done), Math.max(0, total));
            }
            default -> {
                double diff = Math.abs(current - target);
                percent = diff <= 1 ? 100 : clamp(100 - (diff / Math.max(target, 1)) * 100);
                label = "Maintenance";
                detail = diff <= 1 ? "On target weight" : String.format("%.1f kg from target", diff);
            }
        }

        return new GoalProgress(percent, label, detail, start, current, target);
    }

    public GoalProgress getGoalProgressForMember(int memberId) throws SQLException {
        Member member = memberDAO.findById(memberId);
        Progress latest = progressDAO.getLatestByMember(memberId);
        Progress first = progressDAO.getFirstByMember(memberId);
        return calculateGoalProgress(member, latest, first);
    }

    public PeriodStats getPeriodStats(int memberId, LocalDate since) throws SQLException {
        List<Progress> history = progressDAO.getHistoryByMember(memberId);
        List<Progress> inPeriod = history.stream()
                .filter(p -> p.getRecordDate() != null && !LocalDate.parse(p.getRecordDate()).isBefore(since))
                .sorted(Comparator.comparing(Progress::getRecordDate))
                .toList();

        int workouts = (int) inPeriod.stream().filter(Progress::isWorkoutCompleted).count();
        double weightChange = 0;
        if (inPeriod.size() >= 2) {
            weightChange = inPeriod.get(inPeriod.size() - 1).getCurrentWeight()
                         - inPeriod.get(0).getCurrentWeight();
        }
        double avgBmi = inPeriod.stream().filter(p -> p.getBmi() > 0).mapToDouble(Progress::getBmi).average().orElse(0);
        double avgBf = inPeriod.stream().filter(p -> p.getBodyFatPercentage() > 0)
                .mapToDouble(Progress::getBodyFatPercentage).average().orElse(0);

        return new PeriodStats(inPeriod.size(), workouts, weightChange, avgBmi, avgBf);
    }

    public AdminProgressStats getAdminStats() throws SQLException {
        List<Member> members = memberDAO.getAllMembers();
        List<MemberImprovement> improvements = new ArrayList<>();
        double totalProgress = 0;
        int withProgress = 0;
        int weightLoss = 0;
        int weightGain = 0;

        for (Member m : members) {
            Progress latest = progressDAO.getLatestByMember(m.getId());
            Progress first = progressDAO.getFirstByMember(m.getId());
            if (latest == null) continue;

            GoalProgress gp = calculateGoalProgress(m, latest, first);
            totalProgress += gp.percent();
            withProgress++;

            double change = gp.currentWeight() - gp.startWeight();
            String goal = m.getGoal() != null ? m.getGoal() : "Maintenance";
            if ("Weight Loss".equals(goal) && change < -0.5) weightLoss++;
            if (("Weight Gain".equals(goal) || "Muscle Gain".equals(goal)) && change > 0.5) weightGain++;

            improvements.add(new MemberImprovement(m.getFullName(), m.getId(), Math.abs(change), goal));
        }

        improvements.sort(Comparator.comparingDouble(MemberImprovement::improvementKg).reversed());

        return new AdminProgressStats(
                withProgress > 0 ? totalProgress / withProgress : 0,
                weightLoss,
                weightGain,
                improvements.stream().limit(5).toList(),
                progressDAO.getRecentUpdates(5)
        );
    }

    public long daysSinceJoining(Member member) {
        if (member == null || member.getJoiningDate() == null || member.getJoiningDate().isBlank()) return 0;
        try {
            return ChronoUnit.DAYS.between(LocalDate.parse(member.getJoiningDate()), LocalDate.now());
        } catch (Exception e) {
            return 0;
        }
    }

    /** Sync member profile weight/BMI from latest progress record. */
    public void syncMemberFromLatestProgress(int memberId) throws SQLException {
        Member member = memberDAO.findById(memberId);
        Progress latest = progressDAO.getLatestByMember(memberId);
        if (member == null || latest == null) return;

        if (latest.getCurrentWeight() > 0) member.setCurrentWeight(latest.getCurrentWeight());
        if (latest.getTargetWeight() > 0) member.setGoalWeight(latest.getTargetWeight());
        if (latest.getBmi() > 0) member.setBmi(latest.getBmi());
        if (latest.getBodyFatPercentage() > 0) member.setBodyFat(latest.getBodyFatPercentage());
        memberDAO.updateMember(member);
    }

    public ProgressDAO getDao() { return progressDAO; }

    private static double clamp(double v) {
        return Math.max(0, Math.min(100, v));
    }
}

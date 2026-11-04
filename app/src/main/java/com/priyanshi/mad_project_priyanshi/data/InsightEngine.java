package com.priyanshi.mad_project_priyanshi.data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class InsightEngine {

    // How many reviewed decisions we need before showing a pattern
    public static final int MIN_SAMPLES = 3;

    public static class CategoryStat {
        public String category;
        public double ratio;   // average of (actual days / estimated days)
        public int count;
    }

    public static class Result {
        public int reviewedCount;
        public String headline;
        public String headlineDetail;
        public List<CategoryStat> categoryStats = new ArrayList<>();
        public String calibrationText;
        public String optimismText;
    }

    public static Result analyze(List<Decision> reviewed) {
        Result r = new Result();
        r.reviewedCount = reviewed.size();

        // 1. Time accuracy per category
        Map<String, List<Decision>> byCategory = new LinkedHashMap<>();
        for (Decision d : reviewed) {
            if (!byCategory.containsKey(d.category)) {
                byCategory.put(d.category, new ArrayList<Decision>());
            }
            byCategory.get(d.category).add(d);
        }

        CategoryStat biggest = null;
        for (Map.Entry<String, List<Decision>> e : byCategory.entrySet()) {
            double sum = 0;
            int n = 0;
            for (Decision d : e.getValue()) {
                if (d.estimatedDays > 0 && d.actualDays != null) {
                    sum += d.actualDays / (double) d.estimatedDays;
                    n++;
                }
            }
            if (n >= MIN_SAMPLES) {
                CategoryStat s = new CategoryStat();
                s.category = e.getKey();
                s.ratio = sum / n;
                s.count = n;
                r.categoryStats.add(s);
                if (biggest == null || Math.abs(s.ratio - 1) > Math.abs(biggest.ratio - 1)) {
                    biggest = s;
                }
            }
        }

        // 2. Headline insight
        if (biggest == null) {
            r.headline = "Not enough data yet";
            r.headlineDetail = "Review at least " + MIN_SAMPLES
                    + " decisions in the same category to see patterns. You have "
                    + r.reviewedCount + " reviewed so far.";
        } else {
            String name = biggest.category.toLowerCase(Locale.US);
            String times = String.format(Locale.US, "%.1f", biggest.ratio);
            if (biggest.ratio > 1.15) {
                r.headline = "You tend to underestimate the time required for " + name + " decisions.";
                r.headlineDetail = "They take about " + times + "× longer than you plan.";
            } else if (biggest.ratio < 0.85) {
                r.headline = "You usually finish " + name + " decisions faster than you expect.";
                r.headlineDetail = "They take about " + times + "× the time you plan.";
            } else {
                r.headline = "Your time estimates for " + name + " decisions are accurate.";
                r.headlineDetail = "You are within 15% of your plan. Keep it up.";
            }
        }

        // 3. Optimism gap and calibration (need enough reviews overall)
        if (reviewed.size() < MIN_SAMPLES) {
            r.optimismText = "Review at least " + MIN_SAMPLES + " decisions to see this.";
            r.calibrationText = "Review at least " + MIN_SAMPLES + " decisions to see this.";
        } else {
            double gapSum = 0;
            double confSum = 0;
            int good = 0;
            for (Decision d : reviewed) {
                gapSum += d.expectedScore - d.actualScore;
                confSum += d.confidence;
                if (d.actualScore >= 4) {
                    good++;
                }
            }
            double gap = gapSum / reviewed.size();
            double avgConf = confSum / reviewed.size();
            double successRate = 100.0 * good / reviewed.size();

            String gapText = String.format(Locale.US, "%.1f", Math.abs(gap));
            if (gap > 0.3) {
                r.optimismText = "You rate expected outcomes " + gapText + " points higher than reality.";
            } else if (gap < -0.3) {
                r.optimismText = "Outcomes usually beat your expectations by " + gapText + " points.";
            } else {
                r.optimismText = "Your expectations match reality well.";
            }

            r.calibrationText = "On average you are " + Math.round(avgConf)
                    + "% confident, but only " + Math.round(successRate)
                    + "% of your decisions turn out well (4/5 or better).";
        }

        return r;
    }
}
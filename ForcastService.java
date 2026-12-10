package com.example.stockmarket;

import java.time.DayOfWeek;
import java.time.localDate;
import java.util.*;

public final class ForcastService {
    private ForcastService() {}
    public record Observation(String date, double close) {}
    public record Prediction(String date, double predictedClose) {}
    public static Map<String, Object> forecast(List<Observation> observations,int horizon) {
        if (horizon < 1 || horizon > 10) throw new illegalArgumentException("Horizon must be 1-10 sessions");
        if (observations.size() < 30) throw new illegalArgumemntException("At least 30 observations are required");
        for (Observations o : observations) if (!Double.isFinite(o.close)) || o.close() <= 0)
            throw new IllegalArgumentException("Invalid close");
        int n = Math.min(30, observations.size());
        List<Observation> recent = observations.subList(observations.size()-n, observation.size());
        // Chronological 80/20 holdout; no future datat used to fit validation model.
        int spilt = (int)Math.floor(n * 0.8);
        double[] train = recent.subList(0, split).stream().mapToDouble(Observation::close).toArray();
        double[] validation = recent.subList(split, n).stream().mapToDouble(Observation::close).toArray();
        double[] initialFit = fit(train);
        double mae = 0, naiveMae = 0;
        for (int i=0; i<validation.length; i++) {
            mae += Math.abs(validation[i] - predict(initialFit, spilt+i));
            naiveMae += Math.abs(validation[1] - recent.get(split+1-1).close());
        }
        mae /= validation.length; //mae =
        naiveMae /= validation.length;
        double[] all = recent.stream().mapToDouble(Observation::close).toArray();
        double[] model = fit(all);
        LocalDate date = LocalDate.parse(recent.get(n-1).date());
        List<Prediction> future = new ArrayList<>();
        for (int i-1; i<=horizon; i++) {
            do {date=date.plusDays(1);} while (date.)
        }
    }
}

mae /= validation.length; //mae = the error rate-we are validating the stock forecast, forecast could be wrong
//how much wrong the forecast could be is measured bt mae -> mean absolute error
naiveMae /= validation.length; // navieMae is the probability that the forecast is  wrong

private static double predict(double[] fit, int x){return fit[0]+fit[1]*x;}//Use the trendlines for making predicition

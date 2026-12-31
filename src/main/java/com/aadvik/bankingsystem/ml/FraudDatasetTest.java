package com.aadvik.bankingsystem.ml;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FraudDatasetTest {

    private static final String FILE =
            "C:\\Users\\Aadvik\\Desktop\\Personal skill development\\Kaggle\\creditcard.csv";

    private record Result(double score, boolean fraud) {
    }

    public static void main(String[] args) throws Exception {
        List<double[]> data = new ArrayList<>();
        List<Boolean> frauds = new ArrayList<>();

        System.out.println("Reading the file...");
        try (BufferedReader reader = Files.newBufferedReader(Path.of(FILE))) {
            reader.readLine(); // skip the column names
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.replace("\"", "").split(",");
                double[] row = new double[29]; // V1 to V28 and Amount
                for (int i = 0; i < 29; i++) {
                    row[i] = Double.parseDouble(parts[i + 1]);
                }
                data.add(row);
                frauds.add(parts[30].equals("1"));
            }
        }
        long totalFrauds = frauds.stream().filter(f -> f).count();
        System.out.println("Transactions: " + data.size() + ", real frauds: " + totalFrauds);

        System.out.println("Building the forest...");
        IsolationForest forest = new IsolationForest(data); // the fraud column is not given

        System.out.println("Scoring...");
        List<Result> results = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            results.add(new Result(forest.score(data.get(i)), frauds.get(i)));
        }
        results.sort((a, b) -> Double.compare(b.score(), a.score())); // most unusual first

        for (double percent : new double[] { 0.1, 0.5, 1, 2, 5, 10 }) {
            int checked = (int) Math.round(data.size() * percent / 100);
            long found = results.subList(0, checked).stream().filter(Result::fraud).count();
            System.out.printf("Top %.1f%% (%d transactions): %d of %d frauds found (%.1f%%)%n",
                    percent, checked, found, totalFrauds, 100.0 * found / totalFrauds);
        }

        // AUC: chance that a fraud gets a higher score than a normal transaction
        long normalSeen = 0;
        double wins = 0;
        long totalNormal = data.size() - totalFrauds;
        for (Result result : results) {
            if (result.fraud()) {
                wins += totalNormal - normalSeen;
            } else {
                normalSeen++;
            }
        }
        System.out.printf("AUC: %.3f%n", wins / ((double) totalFrauds * totalNormal));
    }
}
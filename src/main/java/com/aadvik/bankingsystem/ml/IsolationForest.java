package com.aadvik.bankingsystem.ml;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class IsolationForest {

    private static final int TREES = 200;
    private static final int SAMPLE_SIZE = 256;

    private final Random random = new Random(42);
    private final List<Node> trees = new ArrayList<>();
    private final int sampleSize;

    private static class Node {
        int feature;
        double splitValue;
        Node left;
        Node right;
        int size;
    }

    public IsolationForest(List<double[]> data) {
        sampleSize = Math.min(SAMPLE_SIZE, data.size());
        int maxDepth = (int) Math.ceil(Math.log(sampleSize) / Math.log(2));
        for (int i = 0; i < TREES; i++) {
            List<double[]> sample = new ArrayList<>(data);
            Collections.shuffle(sample, random);
            trees.add(build(sample.subList(0, sampleSize), 0, maxDepth));
        }
    }

    // Splits the data at a random value, again and again
    private Node build(List<double[]> rows, int depth, int maxDepth) {
        Node node = new Node();
        node.size = rows.size();
        if (depth >= maxDepth || rows.size() <= 1) {
            return node;
        }

        int feature = random.nextInt(rows.get(0).length);
        double min = rows.stream().mapToDouble(r -> r[feature]).min().getAsDouble();
        double max = rows.stream().mapToDouble(r -> r[feature]).max().getAsDouble();
        if (min == max) {
            return node;
        }

        double splitValue = min + random.nextDouble() * (max - min);
        List<double[]> left = new ArrayList<>();
        List<double[]> right = new ArrayList<>();
        for (double[] row : rows) {
            if (row[feature] <= splitValue) {
                left.add(row);
            } else {
                right.add(row);
            }
        }

        node.feature = feature;
        node.splitValue = splitValue;
        node.left = build(left, depth + 1, maxDepth);
        node.right = build(right, depth + 1, maxDepth);
        return node;
    }

    // Score is between 0 and 1. Closer to 1 means more unusual
    public double score(double[] row) {
        double total = 0;
        for (Node tree : trees) {
            total += pathLength(tree, row);
        }
        double averagePath = total / trees.size();
        return Math.pow(2, -averagePath / expectedPath(sampleSize));
    }

    // Counts how many splits it takes to separate this row
    private double pathLength(Node node, double[] row) {
        int depth = 0;
        while (node.left != null) {
            node = row[node.feature] <= node.splitValue ? node.left : node.right;
            depth++;
        }
        return depth + expectedPath(node.size);
    }

    // Average number of splits expected for n rows
    private double expectedPath(int n) {
        if (n <= 1) {
            return 0;
        }
        if (n == 2) {
            return 1;
        }
        return 2 * (Math.log(n - 1) + 0.5772156649) - 2.0 * (n - 1) / n;
    }
}
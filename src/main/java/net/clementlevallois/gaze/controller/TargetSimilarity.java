package net.clementlevallois.gaze.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Visits each qualifying pair once, using every target supplied for each source. */
final class TargetSimilarity {
    @FunctionalInterface
    interface EdgeConsumer {
        void accept(int source, int target, int sharedTargets, double cosine);
    }

    private final Map<String, Set<String>> targets;
    final List<String> sources;

    TargetSimilarity(Map<String, Set<String>> targets) {
        this.targets = targets;
        this.sources = new ArrayList<>(targets.keySet());
    }

    void forEachEdge(int minimum, EdgeConsumer consumer) {
        for (int i = 0; i < sources.size(); i++) {
            Set<String> left = targets.get(sources.get(i));
            for (int j = 0; j < i; j++) {
                Set<String> right = targets.get(sources.get(j));
                int count = left.size() <= right.size() ? intersectionSize(left, right) : intersectionSize(right, left);
                if (count > 0 && count >= minimum) {
                    double cosine = count / Math.sqrt((double) left.size() * right.size());
                    consumer.accept(i, j, count, cosine);
                }
            }
        }
    }

    private static int intersectionSize(Set<String> smaller, Set<String> larger) {
        int count = 0;
        for (String target : smaller) {
            if (larger.contains(target)) {
                count++;
            }
        }
        return count;
    }
}

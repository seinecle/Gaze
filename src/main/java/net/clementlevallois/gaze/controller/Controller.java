/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package net.clementlevallois.gaze.controller;

import cern.colt.matrix.impl.SparseDoubleMatrix2D;
import java.util.Map;
import java.util.Set;

/** Exports the weighted similarity edges as CSV and exposes the corresponding matrix. */
public class Controller {
    private final Map<String, Set<String>> sourceAndTargets;
    private SparseDoubleMatrix2D similarityMatrixColt;

    public Controller(Map<String, Set<String>> sourceAndTargets) {
        this.sourceAndTargets = sourceAndTargets;
    }

    public String run(int minTargetsInCommon) {
        TargetSimilarity similarity = new TargetSimilarity(sourceAndTargets);
        int size = similarity.sources.size();
        similarityMatrixColt = new SparseDoubleMatrix2D(size, size);
        StringBuilder csv = new StringBuilder("source,target,Weight,type").append(System.lineSeparator());
        similarity.forEachEdge(minTargetsInCommon, (i, j, count, cosine) -> {
            similarityMatrixColt.setQuick(i, j, cosine);
            csv.append(similarity.sources.get(i)).append(',').append(similarity.sources.get(j)).append(',')
                    .append(cosine).append(",undirected").append(System.lineSeparator());
        });
        return csv.toString();
    }

    public SparseDoubleMatrix2D getSimilarityMatrixColt() {
        return similarityMatrixColt;
    }
}

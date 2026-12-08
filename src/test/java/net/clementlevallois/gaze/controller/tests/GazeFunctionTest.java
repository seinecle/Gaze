/*
 * Copyright Clement Levallois 2021-2023
 * SPDX-License-Identifier: MIT
 */
package net.clementlevallois.gaze.controller.tests;

import java.util.HashSet;
import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.clementlevallois.gaze.controller.SimilarityFunction;
import net.clementlevallois.gaze.controller.Controller;
import org.gephi.graph.api.Edge;
import org.gephi.graph.api.GraphController;
import org.gephi.graph.api.GraphModel;
import org.gephi.graph.api.Node;
import org.gephi.io.importer.api.Container;
import org.gephi.io.importer.api.ContainerUnloader;
import org.gephi.io.importer.api.ImportController;
import org.gephi.io.importer.plugin.file.ImporterGEXF;
import org.gephi.io.importer.spi.FileImporter;
import org.gephi.io.processor.plugin.DefaultProcessor;
import org.gephi.project.api.ProjectController;
import org.junit.Assert;
import org.junit.Test;
import org.openide.util.Lookup;

/**
 *
 * @author LEVALLOIS
 */
public class GazeFunctionTest {

    @Test
    public void countsEveryTargetBeyondOneThousand() {
        Set<String> targets = new HashSet<>();
        for (int i = 0; i < 1200; i++) {
            targets.add("target" + i);
        }
        Set<String> extended = new HashSet<>(targets);
        extended.add("extra");
        Map<String, Set<String>> inputs = Map.of("A", targets, "B", extended);
        Controller csv = new Controller(inputs);
        String[] rows = csv.run(1200).split("\\R");
        Assert.assertEquals(2, rows.length);
        double expected = 1200 / Math.sqrt(1200d * 1201);
        Assert.assertEquals(expected, Double.parseDouble(rows[1].split(",")[2]), 1e-12);
        Assert.assertEquals(expected, csv.getSimilarityMatrixColt().get(1, 0), 1e-12);
        String gexf = new SimilarityFunction().createSimilarityGraph(inputs, 1200);
        GraphModel model = importGraph(gexf);
        Assert.assertEquals(1, model.getGraph().getEdgeCount());
        Edge edge = model.getGraph().getEdges().toArray()[0];
        Assert.assertEquals(1200, edge.getAttribute("shared targets"));
        Assert.assertEquals(expected, edge.getWeight(), 1e-6);
    }

    @Test
    public void similarityFunction() {
        SimilarityFunction sim = new SimilarityFunction();
        Set<String> targets1 = Set.of("1", "2", "3");
        Set<String> targets2 = Set.of("1", "2", "3");
        Set<String> targets3 = Set.of("4", "5", "6");

        Map<String, Set<String>> sourcesAndTargets = new HashMap();
        sourcesAndTargets.put("A", targets1);
        sourcesAndTargets.put("B", targets2);
        sourcesAndTargets.put("C", targets3);

        String gexf = sim.createSimilarityGraph(sourcesAndTargets, 1);

        GraphModel gm = importGraph(gexf);
        Node nodeA = null;
        Node nodeB = null;
        Node nodeC = null;

        for (Node node : gm.getGraph().getNodes()) {
            switch (node.getLabel()) {
                case "A" -> nodeA = node;
                case "B" -> nodeB = node;
                case "C" -> nodeC = node;
            }

        }

        Edge edgeAB = gm.getGraph().getEdge(nodeA, nodeB);
        Edge edgeAC = gm.getGraph().getEdge(nodeA, nodeC);

        Assert.assertEquals(1d, edgeAB.getWeight(), 0d);
        Assert.assertNotNull(nodeC);
        Assert.assertNull(edgeAC);

    }
    private GraphModel importGraph(String gexf) {
        ProjectController projectController = Lookup.getDefault().lookup(ProjectController.class);
        GraphController graphController = Lookup.getDefault().lookup(GraphController.class);
        ImportController importController = Lookup.getDefault().lookup(ImportController.class);
        projectController.newProject();
        Container container = null;
        FileImporter fi = new ImporterGEXF();
        container = importController.importFile(new StringReader(gexf), fi);
        container.closeLoader();
        DefaultProcessor processor = new DefaultProcessor();
        processor.setWorkspace(projectController.getCurrentWorkspace());
        processor.setContainers(new ContainerUnloader[]{container.getUnloader()});
        processor.process();
        return graphController.getGraphModel();
    }
}

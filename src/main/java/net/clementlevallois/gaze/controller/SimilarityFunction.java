/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.clementlevallois.gaze.controller;

import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.gephi.graph.api.Column;
import org.gephi.graph.api.Edge;
import org.gephi.graph.api.Graph;
import org.gephi.graph.api.GraphController;
import org.gephi.graph.api.GraphFactory;
import org.gephi.graph.api.GraphModel;
import org.gephi.graph.api.Node;
import org.gephi.io.exporter.api.ExportController;
import org.gephi.io.exporter.plugin.ExporterGEXF;
import org.gephi.project.api.Project;
import org.gephi.project.api.ProjectController;
import org.gephi.project.api.Workspace;
import org.openide.util.Exceptions;
import org.openide.util.Lookup;

/**
 *
 * @author LEVALLOIS
 */
public class SimilarityFunction {

    public String createSimilarityGraph(Map<String, Set<String>> sourcesAndTargets, int minTargetsInCommon) {
        try {
            ProjectController pc = Lookup.getDefault().lookup(ProjectController.class);
            Project project = pc.newProject();
            try {
                Workspace workspace = project.getCurrentWorkspace();
                GraphModel gm = Lookup.getDefault().lookup(GraphController.class).getGraphModel(workspace);
                Graph graph = gm.getGraph();
                GraphFactory factory = gm.factory();
                Column sharedTargets = gm.getEdgeTable().addColumn("shared targets", Integer.class);
                TargetSimilarity similarity = new TargetSimilarity(sourcesAndTargets);
                List<Node> nodes = new ArrayList<>(similarity.sources.size());
                for (String source : similarity.sources) {
                    Node node = factory.newNode(String.valueOf(nodes.size()));
                    node.setLabel(source);
                    graph.addNode(node);
                    nodes.add(node);
                }

                similarity.forEachEdge(minTargetsInCommon, (i, j, count, cosine) -> {
                    Edge edge = factory.newEdge(nodes.get(i), nodes.get(j), 0, cosine, false);
                    edge.setAttribute(sharedTargets, count);
                    graph.addEdge(edge);
                });

                ExportController ec = Lookup.getDefault().lookup(ExportController.class);
                ExporterGEXF exporterGexf = (ExporterGEXF) ec.getExporter("gexf");
                exporterGexf.setWorkspace(workspace);
                exporterGexf.setExportDynamic(false);

                StringWriter stringWriter = new StringWriter();
                ec.exportWriter(stringWriter, exporterGexf);
                stringWriter.close();
                return stringWriter.toString();
            } finally {
                pc.removeProject(project);
            }

        } catch (IOException ex) {
            Exceptions.printStackTrace(ex);
        }

        return "";

    }
}

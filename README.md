# Gaze

Gaze produces a GEXF network from lists of items. Choose the entry point according to what an edge should mean.

| Edge meaning | Input and entry point |
|---|---|
| Two sources have similar target sets | Pass a `Map<String, Set<String>>` and the minimum number of shared targets to `SimilarityFunction.createSimilarityGraph`. The edge weight is cosine similarity. |
| Two items occur in the same list | Pass a `Map<Integer, Multiset<String>>`, the PMI option and the inclusive minimum co-occurrence count to `CoocFunction.createGraphFromCooccurrences`. |

Similarity uses each source’s complete set of distinct targets. The GEXF and CSV entry points use the same intersection count and cosine weight.

For example, if A and B have identical nonempty target sets and C has a disjoint set, a minimum of one shared target produces an A–B edge of weight 1. C remains a node. Compare node labels and weights when testing exports, since generated identifiers can depend on iteration order.

From the repository root, run `mvn clean test`. The [similarity test](src/test/java/net/clementlevallois/gaze/controller/tests/GazeFunctionTest.java) imports the generated graph with Gephi and checks those relationships. See the [license](LICENCE.md) for reuse.

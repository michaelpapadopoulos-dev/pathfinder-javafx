# PathFinder

A JavaFX desktop application for building a transport network on a map. Add places, connect them with named routes and travel times, then select two places to see the journey, leg by leg.

![Illustrated ferry route from Norvik via Lindvik and Sundby to Sandvik, taking 45 minutes](docs/route-example.png)

*Illustration of the sample network, not an application screenshot. The app shows the itinerary and total time in a dialog.*

## Run the application

Use **JDK 21** and **Maven 3.9**. From the directory containing `pom.xml`, run:

```sh
mvn clean javafx:run
```

Maven downloads JavaFX on the first run. In IntelliJ IDEA, open `pom.xml` as a project, select JDK 21 and run the Maven goal `javafx:run`. Keep the working directory set to the project root so the app can find the map and network files.

## Try the sample journey

1. Choose **File → Open** to load the seven fictional ports and their ferry connections.
2. Click the markers for **Norvik** and **Sandvik**, in that order. The selected markers turn red.
3. Click **Find Path**. The three crossings take 12, 18 and 15 minutes, for a total of **45 minutes**.
4. To change a crossing, deselect both ports, select two directly connected ports and choose **Change Connection**. Run the search again to see the new total.

To build your own network, choose **File → New Map**. Click **New Place**, click the map and enter a name. Add a second place, select both markers and choose **New Connection**.

**File → Save** overwrites `europa.graph` in the working directory. Make a copy first to keep the sample network. **File → Save Image** writes a snapshot to `capture.png`.

## How route search works

- [ListGraph](src/main/java/ListGraph.java) stores an undirected, weighted graph using adjacency lists. Each connection has an [edge](src/main/java/Edge.java) in each direction, with the same name and travel time.
- A recursive depth-first search (DFS) records predecessors. The application reconstructs a path from the destination back to the starting point. It finds **a valid route**, not necessarily the shortest or fastest one.
- [PathFinder](src/main/java/PathFinder.java) handles map interactions, file operations and unsaved changes. [PathDialog](src/main/java/PathDialog.java) lists the connections and adds up their travel times.

## Project background

Anders Rydberg and Michail Papadopoulos developed PathFinder together for Programming 2 at Stockholm University in spring 2022.

The original Java application logic is unchanged. The Maven configuration, this documentation, the illustrated route and the fictional island network were added for the portfolio edition. The new map keeps the filename `europa.gif` expected by the original application.

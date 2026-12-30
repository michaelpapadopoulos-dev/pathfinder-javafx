# PathFinder

PathFinder is a JavaFX desktop app for building a transport network on a map. Add places, connect them and give each connection a name and a travel time. Select two places to see the route between them and the total time.

![Example route from Stockholm to Amsterdam via Copenhagen and Berlin. The three legs take 320, 420 and 340 minutes.](docs/route-example.png)

*Route illustration, not a screenshot. The app marks the two selected cities in red and shows the itinerary in a dialog.*

## Run the application

Use **JDK 21** and **Maven 3.9**. Run this command from the directory containing `pom.xml`:

```sh
mvn clean javafx:run
```

In IntelliJ IDEA, open `pom.xml` as a Maven project, select JDK 21 and run the Maven goal `javafx:run`. Keep the working directory set to the project root so PathFinder can read the map and the network.

## Try a route

1. Choose **File → Open** to load the sample network of 15 European cities and 14 two-way connections.
2. Click the marker for **Stockholm**, then the one for **Amsterdam**.
3. Click **Find Path**. The result should read:

```text
to Copenhagen by Rail 01 takes 320
to Berlin by Rail 02 takes 420
to Amsterdam by Rail 03 takes 340
Total 1080
```

The total is **1,080 minutes (18 hours)**. The cities are real, but the rail links and times are examples, not railway tracks or timetables.

To try a different travel time, deselect both cities. Select **Stockholm** and **Copenhagen**, click **Change Connection** and change 320 to 300. Repeat the original search. The total should now be 1,060 minutes.

## Build and save a network

**File → New Map** opens the same map without any cities. Choose **New Place**, click the map and enter a name. Add another place, select both markers and choose **New Connection**.

**File → Save** overwrites `europa.graph`. Make a copy first if you want to keep the sample network. **File → Save Image** saves the application window as `capture.png`.

## How the search works

[ListGraph](src/main/java/ListGraph.java) stores an undirected, weighted graph using adjacency lists. Each connection consists of two [edges](src/main/java/Edge.java), one in each direction, with the same name and weight.

A recursive depth-first search (DFS) records each city's predecessor. PathFinder follows those links backwards from the destination to reconstruct the route. The sample network is a tree, so each pair of cities has one simple path. If you add alternative connections, DFS still finds **a route**, not necessarily the fastest one.

[PathFinder](src/main/java/PathFinder.java) handles map interactions and file operations. [PathDialog](src/main/java/PathDialog.java) lists the legs and sums their travel times.

## Project background

Anders Rydberg and Michail Papadopoulos developed PathFinder together for Programming 2 at Stockholm University in spring 2022. The portfolio version adds a Maven setup, a European sample network, a map and documentation. The original Java source files are unchanged.

The map uses [Natural Earth II with shaded relief and water](https://www.naturalearthdata.com/downloads/50m-raster-data/50m-natural-earth-2/) at 1:50 million. [City coordinates](https://geogra.org/en/geography-games/europe/capitals-of-europe) were projected onto the same European grid (EPSG:3035) and rounded to the nearest pixel. Keep `europa.gif` and `europa.graph` together: the graph stores pixel positions for this specific 960 × 688 map.

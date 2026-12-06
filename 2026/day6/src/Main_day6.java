record Point(int x, int y) {
}

void main() throws Exception {
    var values = readFile();
    long startTime = System.nanoTime();
    IO.println("Part one: " + partOne(values));
    IO.println("Part two: " + partTwo(values));
    long stopTime = System.nanoTime();
    IO.println("Duration : " + TimeUnit.NANOSECONDS.toMillis(stopTime - startTime) + "ms");
}

List<List<String>> readFile() throws IOException {
    return Files.readAllLines(Paths.get("input.txt"))
            .stream()
            .map(s -> List.of(s.split("-")))
            .toList();
}

Map<Integer, Set<Integer>> getLinks(List<List<String>> values) {
    Map<Integer, Set<Integer>> map = new HashMap<>();
    for (List<String> line : values) {
        var first = Integer.parseInt(line.get(0));
        var second = line.get(1).split(",");
        for (var s : second) {
            var secondInt = Integer.parseInt(s);
            map.computeIfAbsent(first, _ -> new HashSet<>()).add(secondInt);
            map.computeIfAbsent(secondInt, _ -> new HashSet<>()).add(first);
        }
    }
    return map;
}


Map<Integer, Integer> distancesFrom(Map<Integer, Set<Integer>> links, int start) {
    Map<Integer, Integer> distances = new HashMap<>();
    var pending = new ArrayDeque<Integer>();
    distances.put(start, 0);
    pending.addLast(start);
    while (!pending.isEmpty()) {
        var current = pending.removeFirst();
        for (var neighbor : links.get(current)) {
            if (!distances.containsKey(neighbor)) {
                distances.put(neighbor, distances.get(current) + 1);
                pending.addLast(neighbor);
            }
        }
    }
    return distances;
}


int getPart1Result(List<List<String>> values) {
    var links = getLinks(values);
    var corners = links.entrySet().stream()
            .filter(entry -> entry.getValue().size() == 2)
            .map(Map.Entry::getKey)
            .sorted()
            .toList();

    // Imagine c'est un rectangle ABCD
    var pointA = corners.getFirst();
    var fromA = distancesFrom(links, pointA);

    // Pour trouver la distance à la diagonale opposée
    var oppositeDistanceC = corners.stream().mapToInt(fromA::get).max().orElseThrow();
    var pointC = corners.stream().filter(point -> fromA.get(point) == oppositeDistanceC).findFirst().orElseThrow();

    var fromC = distancesFrom(links, pointC);

    var pointB = corners.stream().filter(point -> !point.equals(pointA) && !point.equals(pointC)).findFirst().orElseThrow();
    var fromB = distancesFrom(links, pointB);

    var fromAAtHalf = fromA.entrySet().stream()
            .filter(entry -> entry.getValue() == oppositeDistanceC / 2)
            .map(Map.Entry::getKey).toList();

    var fromBAtHalf = fromB.entrySet().stream()
            .filter(entry -> entry.getValue() == oppositeDistanceC / 2)
            .map(Map.Entry::getKey).toList();

    var fromCAtHalf = fromC.entrySet().stream()
            .filter(entry -> entry.getValue() == oppositeDistanceC / 2)
            .map(Map.Entry::getKey).toList();

    return fromAAtHalf.stream()
            .filter(fromBAtHalf::contains)
            .filter(fromCAtHalf::contains)
            .findFirst()
            .orElseThrow();
}

Map<Integer, Point> getPart2Result(List<List<String>> values, Map<Integer, Point> knownCoords) {
    var links = getLinks(values);
    var corners = links.entrySet().stream()
            .filter(entry -> entry.getValue().size() == 2)
            .map(Map.Entry::getKey)
            .sorted()
            .toList();
    var origin = corners.getFirst();

    var fromOrigin = distancesFrom(links, origin);

    // Pour trouver la distance à la diagonale opposée
    var oppositeDistance = corners.stream().mapToInt(fromOrigin::get).max().orElseThrow();

    // Pour trouver un des autres points du rectangle qui n'est pas la diagonale (osef après de si c'est le petit ou grand)
    var adjacent = corners.stream()
            .filter(corner -> !corner.equals(origin) && fromOrigin.get(corner) < oppositeDistance)
            .findFirst()
            .orElseThrow();
    var width = fromOrigin.get(adjacent);
    var fromAdjacent = distancesFrom(links, adjacent);

    // Plein de triangles
    Map<Integer, Point> grid = new HashMap<>();
    for (var id : links.keySet()) {
        var x = (fromOrigin.get(id) - fromAdjacent.get(id) + width) / 2;
        var y = fromOrigin.get(id) - x;
        grid.put(id, new Point(x, y));
    }

    var gridAnchor1 = grid.get(1);
    var gridAnchor2 = grid.get(2);
    var gridAnchor3 = grid.get(3);
    var knownAnchor1 = knownCoords.get(1);
    var knownAnchor2 = knownCoords.get(2);
    var knownAnchor3 = knownCoords.get(3);

    // On définit les 2 bases
    long grid21VectorX = (long) gridAnchor2.x() - gridAnchor1.x();
    long grid21VectorY = (long) gridAnchor2.y() - gridAnchor1.y();
    long grid31VectorX = (long) gridAnchor3.x() - gridAnchor1.x();
    long grid31VectorY = (long) gridAnchor3.y() - gridAnchor1.y();

    long anchor21VectorX = (long) knownAnchor2.x() - knownAnchor1.x();
    long anchor21VectorY = (long) knownAnchor2.y() - knownAnchor1.y();
    long anchor31VectorX = (long) knownAnchor3.x() - knownAnchor1.x();
    long anchor31VectorY = (long) knownAnchor3.y() - knownAnchor1.y();

    long determinant = grid21VectorX * grid31VectorY - grid31VectorX * grid21VectorY;

    // Nouvelles coordonnées = Anciennes coordonnées * Matrice de transformation,
    // donc Matrice de transformation = Nouvelles coordonnées * Inv(Anciennes coordonnées)
    long knownXFromGridX = (anchor21VectorX * grid31VectorY - anchor31VectorX * grid21VectorY) / determinant;
    long knownXFromGridY = (anchor31VectorX * grid21VectorX - anchor21VectorX * grid31VectorX) / determinant;
    long knownYFromGridX = (anchor21VectorY * grid31VectorY - anchor31VectorY * grid21VectorY) / determinant;
    long knownYFromGridY = (anchor31VectorY * grid21VectorX - anchor21VectorY * grid31VectorX) / determinant;

    // On part de la lampe 1 à chaque fois
    Map<Integer, Point> result = new TreeMap<>();
    for (var entry : grid.entrySet()) {
        var point = entry.getValue();
        long gridOffsetX = (long) point.x() - gridAnchor1.x();
        long gridOffsetY = (long) point.y() - gridAnchor1.y();
        result.put(entry.getKey(), new Point(
                Math.toIntExact(knownAnchor1.x() + knownXFromGridX * gridOffsetX + knownXFromGridY * gridOffsetY),
                Math.toIntExact(knownAnchor1.y() + knownYFromGridX * gridOffsetX + knownYFromGridY * gridOffsetY)));
    }
    return result;
}

int partOne(List<List<String>> values) {
    return getPart1Result(values);
}

Point partTwo(List<List<String>> values) {
    return getPart2Result(values, Map.of(
            1, new Point(47, 30),
            2, new Point(29, 59),
            3, new Point(56, 35))).get(2026);
}
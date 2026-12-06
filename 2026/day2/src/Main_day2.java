void main() throws Exception {
    List<String> values = readFile();
    long startTime = System.nanoTime();
    for (String s : Arrays.asList("Part one: " + partOne(values), "Part two: " + partTwo(values))) {
        IO.println(s);
    }
    long stopTime = System.nanoTime();
    IO.println("Duration : " + TimeUnit.NANOSECONDS.toMillis(stopTime - startTime) + "ms");
}

List<String> readFile() throws IOException {
    return List.of(Files.readAllLines(Paths.get("input.txt")).getFirst().split(""));
}

int getResult(List<String> values, boolean isPartOne) {
    List<String> waypoints = List.of("r", "o", "y", "g", "b", "v");
    List<String> actualValues = new ArrayList<>(values);
    if (!isPartOne) {
        List<String> sortOrder = List.of("r", "v", "b", "g", "y", "o");
        actualValues.sort(Comparator.comparingInt(sortOrder::indexOf));
    }
    int result = 0;
    int position = 0;
    for (String s : actualValues) {
        int target = waypoints.indexOf(s);
        if (target != -1) {
            int distance = (target - position + waypoints.size()) % waypoints.size();
            result += distance == 0 ? waypoints.size() : distance;
            position = target;
        }
    }
    return result;
}

int partOne(List<String> values) {
    return getResult(values, true);
}

int partTwo(List<String> values) {
    return getResult(values, false);
}

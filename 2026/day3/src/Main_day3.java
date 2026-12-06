record Position(int x, int y) {}

void main() throws Exception {
    Set<Position> values = readFile();
    long startTime = System.nanoTime();
    IO.println("Part one: " + partOne(values));
    IO.println("Part two: " + partTwo(values));
    long stopTime = System.nanoTime();
    IO.println("Duration : " + TimeUnit.NANOSECONDS.toMillis(stopTime - startTime) + "ms");
}

Set<Position> readFile() throws IOException {
    List<String> lines = Files.readAllLines(Paths.get("input.txt"));
    Set<Position> positions = new HashSet<>();
    for (int row = 0; row < lines.size(); row++) {
        for (int column = 0; column < lines.get(row).length(); column++) {
            if (lines.get(row).charAt(column) == '#') {
                positions.add(new Position(row, column));
            }
        }
    }
    return positions;
}

int getResult(Set<Position> values, boolean isPartOne) {
    List<Position> points = new ArrayList<>(values);
    Set<Set<Position>> squares = new HashSet<>();

    for (int firstIndex = 0; firstIndex < points.size(); firstIndex++) {
        Position first = points.get(firstIndex);
        for (int secondIndex = firstIndex + 1; secondIndex < points.size(); secondIndex++) {
            Position second = points.get(secondIndex);
            int xDifference = second.x() - first.x();
            int yDifference = second.y() - first.y();
            if (isPartOne && xDifference != 0 && yDifference != 0) {
                continue;
            }

            for (int direction = -1; direction <= 1; direction += 2) {
                int offsetX = -direction * yDifference;
                int offsetY = direction * xDifference;
                Position third = new Position(first.x() + offsetX, first.y() + offsetY);
                Position fourth = new Position(second.x() + offsetX, second.y() + offsetY);
                if (values.contains(third) && values.contains(fourth)) {
                    squares.add(Set.of(first, second, third, fourth));
                }
            }
        }
    }

    return squares.size();
}

int partOne(Set<Position> values) {
    return getResult(values, true);
}

int partTwo(Set<Position> values) {
    return getResult(values, false);
}

void main() throws Exception {
    List<Integer> values = readFile();
    long startTime = System.nanoTime();
    IO.println("Part one: " + partOne(values));
    IO.println("Part two: " + partTwo(values));
    long stopTime = System.nanoTime();
    IO.println("Duration : " + TimeUnit.NANOSECONDS.toMillis(stopTime - startTime));
}

List<Integer> readFile() throws IOException {
    return Files.readAllLines(Paths.get("input.txt"))
            .stream()
            .map(Integer::parseInt)
            .collect(Collectors.toList());
}

int getResult(List<Integer> values, boolean isPartOne) {
    Comparator<Map.Entry<Integer, Long>> comparator = isPartOne ? Collections.reverseOrder(Map.Entry.comparingByValue()) : Map.Entry.comparingByValue();
    return values
            .stream()
            .collect(Collectors.groupingBy(i -> i, Collectors.counting()))
            .entrySet()
            .stream()
            .sorted(comparator)
            .map(Map.Entry::getKey)
            .limit(3)
            .reduce(1, (a, b) -> a * b);
}

int partOne(List<Integer> values) {
    return getResult(values, true);
}

int partTwo(List<Integer> values) {
    return getResult(values, false);
}

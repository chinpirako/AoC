void main() throws Exception {
    List<Integer> values = readFile();
    long startTime = System.nanoTime();
    for (String s : Arrays.asList("Part one: " + partOne(values), "Part two: " + partTwo(values))) {
        IO.println(s);
    }
    long stopTime = System.nanoTime();
    IO.println("Duration : " + TimeUnit.NANOSECONDS.toMillis(stopTime - startTime) + "ms");
}

List<Integer> readFile() throws IOException {
    return Files.readAllLines(Paths.get("input.txt"))
            .stream()
            .map(Integer::parseInt)
            .collect(Collectors.toList());
}

int getResult(List<Integer> values, boolean isPartOne) {
    Comparator<Long> comparator = isPartOne ? Comparator.reverseOrder() : Comparator.naturalOrder();
    return values
            .stream()
            .collect(Collectors.groupingBy(i -> i, Collectors.counting()))
            .entrySet()
            .stream()
            .sorted(Map.Entry.comparingByValue(comparator))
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

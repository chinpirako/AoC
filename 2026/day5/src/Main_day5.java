void main() throws Exception {
    List<String> values = readFile();
    long startTime = System.nanoTime();
    IO.println("Part one: " + partOne(values));
    IO.println("Part two: " + partTwo(values));
    long stopTime = System.nanoTime();
    IO.println("Duration : " + TimeUnit.NANOSECONDS.toMillis(stopTime - startTime) + "ms");
}

List<String> readFile() throws IOException {
    return List.of(Files.readAllLines(Paths.get("input.txt")).getFirst().split(" "));
}

Set<List<String>> getAllOperationsCombinations(List<String> input) {
    Set<List<String>> combinations = new HashSet<>();
    for (String s1 : input) {
        combinations.add(List.of(s1));
        for (String s2 : input) {
            combinations.add(List.of(s1, s2));
            for (String s3 : input) {
                combinations.add(List.of(s1, s2, s3));
            }

        }
    }
    return combinations;
}

String applyOperation(String currentValue, String operation) {
    String operationNoBrackets = operation.replace("[", "").replace("]", "");
    if (operationNoBrackets.contains("->")) {
        String sourceValue = operationNoBrackets.split("->")[0];
        String targetValue = operationNoBrackets.split("->")[1];
        return currentValue.replace(sourceValue, targetValue);
    }
    if (operationNoBrackets.equals("bksp")) {
        if (currentValue.length() == 1) return "0";
        return currentValue.substring(0, currentValue.length() - 1);
    }
    if (operationNoBrackets.equals("oct")) {
        return Integer.toString(Integer.parseInt(currentValue), 8);
    }

    if (operationNoBrackets.contains("/")) {
        int divisor = Integer.parseInt(operationNoBrackets.split("/")[1]);
        return Integer.toString(Math.floorDiv(Integer.parseInt(currentValue), divisor));
    }
    if (operationNoBrackets.contains("*")) {
        int multiplier = Integer.parseInt(operationNoBrackets.split("\\*")[1]);
        return Integer.toString(Integer.parseInt(currentValue) * multiplier);
    }

    try {
        Integer.parseInt(operationNoBrackets);
        return currentValue.equals("0") ? operationNoBrackets : currentValue + operationNoBrackets;
    } catch (Exception _) {

    }
    return currentValue;
}

int getResult(List<String> values, boolean isPartOne) {
    Set<String> numbersReached = new HashSet<>();
    var combinations = getAllOperationsCombinations(values);

    for (var combination : combinations) {
        var currentValue = "0";
        for (var operation : combination) {
            currentValue = applyOperation(currentValue, operation);

            if (numbersReached.contains(currentValue)) {
                continue;
            }
            numbersReached.add(currentValue);
        }
    }

    if (!isPartOne) {
        var pending = new ArrayDeque<>(numbersReached);
        while (!pending.isEmpty()) {
            String numberReached = pending.removeFirst();
            for (String operation : values) {
                String currentValue = applyOperation(numberReached, operation);
                if (currentValue.length() <= 4 && numbersReached.add(currentValue)) {
                    pending.addLast(currentValue);
                }
            }
        }
    }

    return numbersReached.stream().mapToInt(Integer::parseInt).sum();
}

int partOne(List<String> values) {
    return getResult(values, true);
}

int partTwo(List<String> values) {
    return getResult(values, false);
}
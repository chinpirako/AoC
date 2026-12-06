void main() throws Exception {
    List<String> values = readFile();
    long startTime = System.nanoTime();
    IO.println("Part one: " + partOne(values));
    IO.println("Part two: " + partTwo(values));
    long stopTime = System.nanoTime();
    IO.println("Duration : " + TimeUnit.NANOSECONDS.toMillis(stopTime - startTime) + "ms");
}

List<String> readFile() throws IOException {
    return Files.readAllLines(Paths.get("input.txt"));
}

int getResult(List<String> values, boolean isPartOne) {
    int result = 0;
    List<String> actualValues = new ArrayList<>(values);
    List<Character> allowedCharCompletion = List.of('r', 'o', 'y', 'g', 'b', 'v');

    if (!isPartOne) {
        String mergedInput = String.join("", actualValues);
        actualValues = List.of(mergedInput);
    }

    for (String value : actualValues) {
        for (int patternLength = 1; patternLength <= value.length(); patternLength++) {
            boolean isCompatible = true;

            char[] pattern = new char[patternLength];
            Arrays.fill(pattern, '?');

            for (int i = 0; i < value.length(); i++) {
                char color = value.charAt(i);
                if (color == '?') continue;

                int indexToFill = i % patternLength;
                if (pattern[indexToFill] != '?' && pattern[indexToFill] != color) {
                    isCompatible = false;
                    break;
                }
                pattern[indexToFill] = color;
            }
            if (!isCompatible) continue;

            for (int i = 0; i < pattern.length; i++) {
                if (pattern[i] == '?') {
                    pattern[i] = allowedCharCompletion.getFirst();
                }
            }

            result += patternLength;
            break;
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
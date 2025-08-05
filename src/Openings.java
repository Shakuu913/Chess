import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Openings {
    List<String> lines;

    public Openings() {
        String filename = "openings.txt";

        try {
            lines = Files.readAllLines(Paths.get(filename));
        } catch (IOException e) {
            throw new RuntimeException();
        }
    }

    public Move get(String currentBoard) {
        List<Integer> matchingIndexes = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).equals(currentBoard) && i + 1 < lines.size()) {
                matchingIndexes.add(i);
            }
        }

        if (matchingIndexes.isEmpty()) {
            return null;
        }

        Random rand = new Random();
        int chosenIndex = matchingIndexes.get(rand.nextInt(matchingIndexes.size()));

        String line = lines.get(chosenIndex + 1);
        String[] divide = line.split(" ");
        int begin = Integer.parseInt(divide[0]), end = Integer.parseInt(divide[1]);

        String openingName = "Unknown Opening";
        for (int j = chosenIndex - 1; j >= 0; j--) {
            if (lines.get(j).contains(":")) {
                openingName = lines.get(j);
                break;
            }
        }

        System.out.println("Playing move from: " + openingName);

        return new Move(begin, end, null);
    }
}

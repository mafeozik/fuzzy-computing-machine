import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

public class SimpleSentiment {

    // Наборы слов (примерный русский лексикон; можно расширять/подгружать из файлов)
    private static final Set<String> POSITIVE = new HashSet<>(Arrays.asList(
            "хороший","отлично","прекрасно","рад","счастлив","удивительно","замечательно",
            "нравится","лучший","удачный","успешный","позитивный","верный","безопасно",
            "любовь","люблю","восхитительно","благодарен","улыбка","улыбаюсь","позитив",
            "супер","классно","приятно","восхищён","энергичный","поддержка","удовлетворён"
    ));

    private static final Set<String> NEGATIVE = new HashSet<>(Arrays.asList(
            "плохой","ужасно","плохо","ненавижу","грустно","печально","ужас","отвратительно",
            "катастрофа","провал","ошибка","сбой","надоедливый","раздражает","злоба",
            "враждебный","боль","терпеть","терять","упасть","разочарован","токсичный","хуже",
            "жаль","бояться","опасно","критика","провалил","ненависть"
    ));

    private static final Set<String> NEGATORS = new HashSet<>(Arrays.asList(
            "не","ни","никогда","без","нет"
    ));

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java SimpleSentiment <input-file>");
            System.exit(1);
        }

        String path = args[0];
        String text;
        try {
            text = new String(Files.readAllBytes(Paths.get(path)), "UTF-8");
        } catch (IOException e) {
            System.err.println("Failed to read file: " + e.getMessage());
            return;
        }

        analyze(text);
    }

    private static void analyze(String text) {
        // Регулярное выражение для извлечения слов (Unicode буквы)
        Pattern wordPattern = Pattern.compile("\\p{L}+");
        Matcher matcher = wordPattern.matcher(text);

        List<String> tokens = new ArrayList<>();
        while (matcher.find()) {
            tokens.add(matcher.group().toLowerCase(Locale.forLanguageTag("ru")));
        }

        int posCount = 0, negCount = 0;
        int negatedPos = 0, negatedNeg = 0;

        for (int i = 0; i < tokens.size(); i++) {
            String w = tokens.get(i);

            boolean isPos = POSITIVE.contains(w);
            boolean isNeg = NEGATIVE.contains(w);

            if (!isPos && !isNeg) continue;

            boolean negated = false;
            // Проверяем окна назад до 3 слов на наличие негатора (простейшая эвристика)
            for (int j = Math.max(0, i - 3); j < i; j++) {
                if (NEGATORS.contains(tokens.get(j))) {
                    negated = true;
                    break;
                }
            }

            if (isPos) {
                if (negated) { negatedPos++; negCount++; }
                else posCount++;
            } else { // isNeg
                if (negated) { negatedNeg++; posCount++; }
                else negCount++;
            }
        }

        int totalMatched = posCount + negCount;
        double sentimentScore = 0.0;
        if (totalMatched != 0) {
            sentimentScore = ((double)(posCount - negCount)) / totalMatched;
        }

        System.out.println("=== Sentiment analysis report ===");
        System.out.println("Matched positive words (effective): " + posCount);
        System.out.println("Matched negative words (effective): " + negCount);
        System.out.println("Negated positive words (counted as negative): " + negatedPos);
        System.out.println("Negated negative words (counted as positive): " + negatedNeg);
        System.out.println("Total matched sentiment words: " + totalMatched);
        System.out.printf(Locale.US, "Raw sentiment score (pos - neg): %d%n", (posCount - negCount));
        System.out.printf(Locale.US, "Normalized sentiment (range -1..1): %.4f%n", sentimentScore);

        String verdict;
        if (sentimentScore > 0.1) verdict = "Положительное";
        else if (sentimentScore < -0.1) verdict = "Отрицательное";
        else verdict = "Нейтральное / смешанное";

        System.out.println("Verdict: " + verdict);
    }
}

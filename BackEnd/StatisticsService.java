package BackEnd;

import java.util.*;
import java.util.stream.*;

public class StatisticsService {

    public double media(List<MatchResult> jogos) {
        return jogos.stream()
                .mapToInt(MatchResult::getGolsTime)
                .average()
                .orElse(0);
    }

    public double mediana(List<MatchResult> jogos) {
        List<Integer> gols = jogos.stream()
                .map(MatchResult::getGolsTime)
                .sorted()
                .collect(Collectors.toList());

        int n = gols.size();
        if (n == 0) return 0;

        return (n % 2 == 0)
                ? (gols.get(n / 2 - 1) + gols.get(n / 2)) / 2.0
                : gols.get(n / 2);
    }

    public int moda(List<MatchResult> jogos) {
        return jogos.stream()
                .map(MatchResult::getGolsTime)
                .collect(Collectors.groupingBy(g -> g, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(0);
    }
}
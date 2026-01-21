package BackEnd;

import java.util.List;

public class ResultAnalyzer {

    public int vitorias(List<MatchResult> jogos) {
        return (int) jogos.stream()
                .filter(j -> j.getGolsTime() > j.getGolsAdversario())
                .count();
    }

    public int empates(List<MatchResult> jogos) {
        return (int) jogos.stream()
                .filter(j -> j.getGolsTime() == j.getGolsAdversario())
                .count();
    }

    public int derrotas(List<MatchResult> jogos) {
        return (int) jogos.stream()
                .filter(j -> j.getGolsTime() < j.getGolsAdversario())
                .count();
    }

    public double taxa(int parte, int total) {
        return total == 0 ? 0 : (parte * 100.0) / total;
    }
}
package BackEnd;

public class MatchResult {

    private final int golsTime;
    private final int golsAdversario;

    public MatchResult(int golsTime, int golsAdversario) {
        this.golsTime = golsTime;
        this.golsAdversario = golsAdversario;
    }

    public int getGolsTime() {
        return golsTime;
    }

    public int getGolsAdversario() {
        return golsAdversario;
    }
}
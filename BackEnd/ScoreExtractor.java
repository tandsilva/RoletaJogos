package BackEnd;

import java.util.*;
import java.util.regex.*;

public class ScoreExtractor {

    // Padrões para capturar placares: "1 x 0", "1-0", "1 - 0", "1×0"
    private static final Pattern[] SCORE_PATTERNS = {
        Pattern.compile("(\\d+)\\s*[xX×]\\s*(\\d+)"),
        Pattern.compile("(\\d+)\\s*[-–]\\s*(\\d+)"),
        Pattern.compile("(\\d+)\\s*:\\s*(\\d+)")
    };

    public List<MatchResult> extract(String rawText) {
        return extractWithTeam(rawText, null);
    }

    public List<MatchResult> extractWithTeam(String rawText, String teamName) {
        List<MatchResult> results = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        
        String[] linhas = rawText.split("\\r?\\n");
        
        // Tenta encontrar placares em cada linha
        for (String linha : linhas) {
            if (results.size() >= 4) break;
            
            for (Pattern pattern : SCORE_PATTERNS) {
                Matcher matcher = pattern.matcher(linha);
                while (matcher.find() && results.size() < 4) {
                    try {
                        int num1 = Integer.parseInt(matcher.group(1));
                        int num2 = Integer.parseInt(matcher.group(2));
                        
                        // Ignora números muito altos (não são placares)
                        if (num1 > 15 || num2 > 15) continue;
                        
                        // Ignora se parecer ser data ou hora
                        if (linha.matches(".*\\d{1,2}[/:\\-]\\d{1,2}[/:\\-]\\d{2,4}.*")) continue;
                        if (linha.matches(".*\\d{1,2}:\\d{2}.*")) continue;
                        
                        String placar = num1 + "x" + num2;
                        String placarInv = num2 + "x" + num1;
                        
                        // Evita duplicatas
                        if (seen.contains(placar) || seen.contains(placarInv)) continue;
                        seen.add(placar);
                        
                        int golsTime, golsAdv;
                        if (teamName != null && linha.toLowerCase().contains(teamName.toLowerCase())) {
                            int timePos = linha.toLowerCase().indexOf(teamName.toLowerCase());
                            int placarPos = matcher.start();
                            
                            if (timePos < placarPos) {
                                golsTime = num1;
                                golsAdv = num2;
                            } else {
                                golsTime = num2;
                                golsAdv = num1;
                            }
                        } else {
                            golsTime = num1;
                            golsAdv = num2;
                        }
                        
                        results.add(new MatchResult(golsTime, golsAdv));
                    } catch (Exception e) {
                        // Ignora erros
                    }
                }
            }
        }
        
        // Se não achou com padrão simples, tenta multi-linha
        if (results.isEmpty()) {
            for (int i = 0; i < linhas.length - 2; i++) {
                if (results.size() >= 4) break;
                
                String linhaAtual = linhas[i].trim();
                
                // Procura por linha só com "x" ou "×"
                if (linhaAtual.equalsIgnoreCase("×") || linhaAtual.equalsIgnoreCase("x")) {
                    try {
                        // Número acima e abaixo do X
                        String num1Str = linhas[i-1].trim();
                        String num2Str = linhas[i+1].trim();
                        
                        if (!num1Str.matches("\\d+") || !num2Str.matches("\\d+")) continue;
                        
                        int num1 = Integer.parseInt(num1Str);
                        int num2 = Integer.parseInt(num2Str);
                        
                        if (num1 > 15 || num2 > 15) continue;
                        
                        String placar = num1 + "x" + num2;
                        if (seen.contains(placar)) continue;
                        seen.add(placar);
                        
                        results.add(new MatchResult(num1, num2));
                    } catch (Exception e) {
                        // Ignora
                    }
                }
            }
        }

        return results;
    }
}
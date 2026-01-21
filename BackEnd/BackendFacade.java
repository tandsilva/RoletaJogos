package BackEnd;

import java.util.*;

public class BackendFacade {
    private final ScoreExtractor extractor = new ScoreExtractor();
    private final StatisticsService stats = new StatisticsService();
    private final ResultAnalyzer analyzer = new ResultAnalyzer();

    public String processToString(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return "╔══════════════════════════════════════╗\n" +
                   "║  ERRO: Nenhum dado recebido          ║\n" +
                   "╚══════════════════════════════════════╝";
        }
        
        String textoLimpo = limparTexto(rawText);
        String time = extrairTimeDoTexto(rawText);
        List<MatchResult> jogos = extractor.extractWithTeam(rawText, time);
        
        StringBuilder saida = new StringBuilder();
        saida.append("╔══════════════════════════════════════╗\n");
        saida.append("║     ESTATÍSTICAS DO TIME             ║\n");
        saida.append("╠══════════════════════════════════════╣\n");
        saida.append("║ Time: ").append(String.format("%-30s", time != null ? time : "-")).append("║\n");
        saida.append("╠══════════════════════════════════════╣\n");
        
        if (!jogos.isEmpty()) {
            double mediaGols = stats.media(jogos);
            int totalJogos = jogos.size();
            int vitorias = analyzer.vitorias(jogos);
            int empates = analyzer.empates(jogos);
            int derrotas = analyzer.derrotas(jogos);
            double taxaVitoria = analyzer.taxa(vitorias, totalJogos);
            double taxaEmpate = analyzer.taxa(empates, totalJogos);
            double taxaDerrota = analyzer.taxa(derrotas, totalJogos);
            
            saida.append("║ Jogos analisados: ").append(String.format("%-19d", totalJogos)).append("║\n");
            saida.append("╠══════════════════════════════════════╣\n");
            saida.append("║ ✓ Vitórias: ").append(String.format("%-3d", vitorias)).append(" (").append(String.format("%5.1f%%", taxaVitoria)).append(")        ║\n");
            saida.append("║ □ Empates:  ").append(String.format("%-3d", empates)).append(" (").append(String.format("%5.1f%%", taxaEmpate)).append(")        ║\n");
            saida.append("║ ✗ Derrotas: ").append(String.format("%-3d", derrotas)).append(" (").append(String.format("%5.1f%%", taxaDerrota)).append(")        ║\n");
            saida.append("╠══════════════════════════════════════╣\n");
            saida.append("║ ⚽ Média de gols/jogo: ").append(String.format("%-14.2f", mediaGols)).append("║\n");
        } else {
            // Mostra texto bruto para debug
            saida.append("║ Nenhum placar encontrado             ║\n");
            saida.append("╠══════════════════════════════════════╣\n");
            saida.append("║ DEBUG - Texto recebido:              ║\n");
            String preview = rawText.substring(0, Math.min(200, rawText.length())).replace("\n", " ");
            saida.append("║ ").append(preview).append("\n");
        }
        
        saida.append("╚══════════════════════════════════════╝");
        
        return saida.toString();
    }
    
    // ========== MÉTODO DE COMPARAÇÃO DE TIMES ==========
    public String compareTeams(String rawText1, String rawText2, String teamName1, String teamName2) {
        List<MatchResult> jogos1 = extractor.extractWithTeam(rawText1, teamName1);
        List<MatchResult> jogos2 = extractor.extractWithTeam(rawText2, teamName2);
        
        StringBuilder saida = new StringBuilder();
        saida.append("╔════════════════════════════════════════════════════════════════╗\n");
        saida.append("║              ⚽ COMPARAÇÃO DE TIMES ⚽                          ║\n");
        saida.append("╠════════════════════════════════════════════════════════════════╣\n");
        saida.append("║  ").append(String.format("%-28s", teamName1.toUpperCase())).append(" VS ").append(String.format("%-28s", teamName2.toUpperCase())).append("║\n");
        saida.append("╠════════════════════════════════════════════════════════════════╣\n");
        
        if (!jogos1.isEmpty() && !jogos2.isEmpty()) {
            // Estatísticas Time 1
            double mediaGols1 = stats.media(jogos1);
            int totalJogos1 = jogos1.size();
            int vitorias1 = analyzer.vitorias(jogos1);
            int empates1 = analyzer.empates(jogos1);
            int derrotas1 = analyzer.derrotas(jogos1);
            double taxaVitoria1 = analyzer.taxa(vitorias1, totalJogos1);
            
            // Estatísticas Time 2
            double mediaGols2 = stats.media(jogos2);
            int totalJogos2 = jogos2.size();
            int vitorias2 = analyzer.vitorias(jogos2);
            int empates2 = analyzer.empates(jogos2);
            int derrotas2 = analyzer.derrotas(jogos2);
            double taxaVitoria2 = analyzer.taxa(vitorias2, totalJogos2);
            
            saida.append("║ Jogos: ").append(String.format("%-23d", totalJogos1)).append(" │ Jogos: ").append(String.format("%-23d", totalJogos2)).append("║\n");
            saida.append("║ ✓ Vitórias: ").append(String.format("%-2d", vitorias1)).append(" (").append(String.format("%4.1f%%", taxaVitoria1)).append(")        │ ✓ Vitórias: ").append(String.format("%-2d", vitorias2)).append(" (").append(String.format("%4.1f%%", taxaVitoria2)).append(")        ║\n");
            saida.append("║ □ Empates:  ").append(String.format("%-2d", empates1)).append(" (").append(String.format("%4.1f%%", analyzer.taxa(empates1, totalJogos1))).append(")        │ □ Empates:  ").append(String.format("%-2d", empates2)).append(" (").append(String.format("%4.1f%%", analyzer.taxa(empates2, totalJogos2))).append(")        ║\n");
            saida.append("║ ✗ Derrotas: ").append(String.format("%-2d", derrotas1)).append(" (").append(String.format("%4.1f%%", analyzer.taxa(derrotas1, totalJogos1))).append(")        │ ✗ Derrotas: ").append(String.format("%-2d", derrotas2)).append(" (").append(String.format("%4.1f%%", analyzer.taxa(derrotas2, totalJogos2))).append(")        ║\n");
            saida.append("╠════════════════════════════════════════════════════════════════╣\n");
            saida.append("║ ⚽ Média gols: ").append(String.format("%-15.2f", mediaGols1)).append(" │ ⚽ Média gols: ").append(String.format("%-15.2f", mediaGols2)).append("║\n");
            saida.append("╠════════════════════════════════════════════════════════════════╣\n");
            
            // Cálculo de probabilidades
            double probVitoria1 = calcularProbabilidade(taxaVitoria1, taxaVitoria2, mediaGols1, mediaGols2);
            double probVitoria2 = calcularProbabilidade(taxaVitoria2, taxaVitoria1, mediaGols2, mediaGols1);
            double probEmpate = Math.max(5, 100 - probVitoria1 - probVitoria2);
            
            // Ajuste para somar 100%
            double total = probVitoria1 + probVitoria2 + probEmpate;
            probVitoria1 = (probVitoria1 / total) * 100;
            probVitoria2 = (probVitoria2 / total) * 100;
            probEmpate = (probEmpate / total) * 100;
            
            saida.append("║           🎯 PROBABILIDADES DO CONFRONTO 🎯                   ║\n");
            saida.append("╠════════════════════════════════════════════════════════════════╣\n");
            saida.append("║ 🏆 Vitória ").append(String.format("%-12s", teamName1)).append(": ").append(String.format("%5.1f%%", probVitoria1)).append("                              ║\n");
            saida.append("║ 🤝 Empate              : ").append(String.format("%5.1f%%", probEmpate)).append("                              ║\n");
            saida.append("║ 🏆 Vitória ").append(String.format("%-12s", teamName2)).append(": ").append(String.format("%5.1f%%", probVitoria2)).append("                              ║\n");
            
        } else if (jogos1.isEmpty() && jogos2.isEmpty()) {
            saida.append("║ ❌ Nenhum dado encontrado para os dois times                  ║\n");
        } else if (jogos1.isEmpty()) {
            saida.append("║ ❌ Nenhum dado encontrado para ").append(String.format("%-28s", teamName1)).append("║\n");
        } else {
            saida.append("║ ❌ Nenhum dado encontrado para ").append(String.format("%-28s", teamName2)).append("║\n");
        }
        
        saida.append("╚════════════════════════════════════════════════════════════════╝");
        
        return saida.toString();
    }
    
    private double calcularProbabilidade(double taxaVitoriaTime, double taxaVitoriaAdv, double mediaGolsTime, double mediaGolsAdv) {
        // Evita divisão por zero
        if (taxaVitoriaTime + taxaVitoriaAdv == 0) return 33.3;
        if (mediaGolsTime + mediaGolsAdv == 0) return 33.3;
        
        double pesoTaxa = 0.6;
        double pesoGols = 0.4;
        
        double scoreTaxa = taxaVitoriaTime / (taxaVitoriaTime + taxaVitoriaAdv);
        double scoreGols = mediaGolsTime / (mediaGolsTime + mediaGolsAdv);
        
        double scoreTotal = (pesoTaxa * scoreTaxa + pesoGols * scoreGols) * 100;
        
        return Math.max(10, Math.min(80, scoreTotal));
    }
    
    private String extrairTimeDoTexto(String texto) {
        // Tenta extrair nome do time de diferentes formatos do Google
        java.util.regex.Pattern[] patterns = {
            // "Últimos jogos do Flamengo"
            java.util.regex.Pattern.compile("(?:jogos|partidas)\\s+(?:do|de)\\s+([A-Za-zÀ-ú]+)", java.util.regex.Pattern.CASE_INSENSITIVE),
            // "Flamengo - Resultados"
            java.util.regex.Pattern.compile("^([A-Za-zÀ-ú]+)\\s*[-–]\\s*(?:resultados|jogos)", java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.MULTILINE),
            // Nome do time antes do placar
            java.util.regex.Pattern.compile("([A-Za-zÀ-ú]+)\\s+\\d+\\s*[xX×]\\s*\\d+", java.util.regex.Pattern.CASE_INSENSITIVE)
        };
        
        for (java.util.regex.Pattern pattern : patterns) {
            java.util.regex.Matcher matcher = pattern.matcher(texto);
            if (matcher.find()) {
                String time = matcher.group(1).trim();
                if (time.length() > 2) {
                    return time;
                }
            }
        }
        return null;
    }
    
    private String limparTexto(String texto) {
        if (texto == null) return "";
        
        String[] linhas = texto.split("\\r?\\n");
        StringBuilder limpo = new StringBuilder();
        
        for (String linha : linhas) {
            // Remove linhas com URLs
            if (linha.contains("http") || linha.contains("www.")) {
                continue;
            }
            // Remove linhas com nomes de sites comuns
            if (linha.matches("(?i).*(fotmob|espn|ogol|flashscore|sofascore|transfermarkt|globoesporte|lance|uol).*")) {
                continue;
            }
            // Remove linhas muito curtas (provavelmente não têm dados úteis)
            if (linha.trim().length() < 5) {
                continue;
            }
            limpo.append(linha).append("\n");
        }
        
        return limpo.toString();
    }
    
    private List<Double> extrairNumeros(String texto, String palavraChave) {
        List<Double> numeros = new ArrayList<>();
        String[] linhas = texto.split("\\r?\\n");
        
        // Padrões para capturar números próximos às palavras-chave
        java.util.regex.Pattern[] patterns = {
            // "average 9.89 corners" ou "corners average 9.89"
            java.util.regex.Pattern.compile("(\\d+[.,]?\\d*)\\s*(" + palavraChave + ")", java.util.regex.Pattern.CASE_INSENSITIVE),
            // "corners: 9.89" ou "corners 9.89"
            java.util.regex.Pattern.compile("(" + palavraChave + ")\\s*:?\\s*(\\d+[.,]?\\d*)", java.util.regex.Pattern.CASE_INSENSITIVE),
            // "média de 9.89 escanteios"
            java.util.regex.Pattern.compile("(average|média)\\s*(de\\s*)?(\\d+[.,]?\\d*)\\s*(" + palavraChave + ")", java.util.regex.Pattern.CASE_INSENSITIVE)
        };
        
        for (String linha : linhas) {
            for (java.util.regex.Pattern pattern : patterns) {
                java.util.regex.Matcher matcher = pattern.matcher(linha);
                if (matcher.find()) {
                    try {
                        // Identifica qual grupo contém o número
                        String valor = null;
                        for (int i = 1; i <= matcher.groupCount(); i++) {
                            if (matcher.group(i) != null && matcher.group(i).matches("\\d+[.,]?\\d*")) {
                                valor = matcher.group(i);
                                break;
                            }
                        }
                        if (valor != null) {
                            valor = valor.replace(",", ".");
                            numeros.add(Double.parseDouble(valor));
                            break; // Encontrou nesta linha, vai para próxima
                        }
                    } catch (Exception e) {
                        // Ignora erros de parsing
                    }
                }
            }
        }
        return numeros;
    }
    
    private double calcularMedia(List<Double> valores) {
        return valores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
    
    private double calcularProbabilidadeGols(double mediaGols) {
        return Math.min(100, (mediaGols / 3.0) * 100);
    }

    private String extrairTime(String texto) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("do ([A-Za-zÀ-ú ]+)", java.util.regex.Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher matcher = pattern.matcher(texto);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }
}

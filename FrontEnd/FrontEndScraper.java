package FrontEnd;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.util.List;

public class FrontEndScraper {

    private WebDriver driver;

    public FrontEndScraper() {
        // Driver será inicializado quando necessário
    }

    private void initializeDriver() {
        if (driver == null) {
            System.setProperty("webdriver.chrome.driver", "bin/chromedriver");
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--headless");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("--user-agent=Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-plugins");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--lang=pt-BR");
            options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
            options.setExperimentalOption("useAutomationExtension", false);
            this.driver = new ChromeDriver(options);
            
            // Esconder que é um bot
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("Object.defineProperty(navigator, 'webdriver', {get: () => undefined})");
        }
    }

    public String coletarResultados(String query) {
        initializeDriver();
        try {
            // Buscar por resultados recentes do time
            String searchQuery = query + " resultados recentes 2026";
            String url = "https://www.google.com/search?q=" + searchQuery.replace(" ", "+") + "&tbm=";
            
            driver.get(url);
            Thread.sleep(5000);
            
            // Tentar clicar em "Ferramentas" e depois "Últimas 24 horas" se disponível
            try {
                // Procura por botão de ferramentas ou filtros
                List<WebElement> toolsButtons = driver.findElements(By.xpath("//div[contains(text(),'Ferramentas') or contains(text(),'Tools')]"));
                if (!toolsButtons.isEmpty()) {
                    toolsButtons.get(0).click();
                    Thread.sleep(1000);
                    
                    // Procura por "Últimas 24 horas" ou "Past 24 hours"
                    List<WebElement> recentButtons = driver.findElements(By.xpath("//div[contains(text(),'Últimas 24 horas') or contains(text(),'Past 24 hours') or contains(text(),'Recente')]"));
                    if (!recentButtons.isEmpty()) {
                        recentButtons.get(0).click();
                        Thread.sleep(2000);
                    }
                }
            } catch (Exception e) {
                // Ignora se não conseguir filtrar por data
            }
            
            // Pegar todo o texto da página
            String pageText = driver.findElement(By.tagName("body")).getText();
            
            // Se não encontrou dados suficientes, tentar busca alternativa
            if (!pageText.contains("x") && !pageText.contains("-")) {
                // Tentar busca no Transfermarkt
                try {
                    String altUrl = "https://www.transfermarkt.com.br/schnellsuche/ergebnis/" + query.replace(" ", "");
                    driver.get(altUrl);
                    Thread.sleep(3000);
                    pageText = driver.findElement(By.tagName("body")).getText();
                } catch (Exception e) {
                    // Se Transfermarkt não funcionar, tentar Flashscore
                    try {
                        String flashUrl = "https://www.flashscore.com.br/equipe/" + query.toLowerCase().replace(" ", "-") + "/";
                        driver.get(flashUrl);
                        Thread.sleep(3000);
                        pageText = driver.findElement(By.tagName("body")).getText();
                    } catch (Exception e2) {
                        // Se Flashscore não funcionar, tentar GloboEsporte
                        try {
                            String globoUrl = "https://ge.globo.com/busca/?q=" + query.replace(" ", "+") + "+resultados";
                            driver.get(globoUrl);
                            Thread.sleep(3000);
                            pageText = driver.findElement(By.tagName("body")).getText();
                        } catch (Exception e3) {
                            // Mantém o texto original do Google
                        }
                    }
                }
            }
            
            return pageText;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public void fechar() {
        if (driver != null) {
            driver.quit();
        }
    }

    // Exemplo de uso: coletarResultados("resultados de futebol 2 x 1")
}
package com.xzymon.arachne.service.scrap;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile(value = "prod")
public class SeleniumScrapingService implements ScrapingService {

	@Value("${list.url.cookies.preload}")
	private String preloadCookiesUrl;

	@Value("${scraping.stq.url.start}")
	private String urlStart;

	@Value("${wdm.forcedDriverVersion:}")
	private String forcedDriverVersion;

	@Value("${webdriver.chrome.driver.path:}")
	private String chromeDriverPath;

	@Value("${scraping.stq.cookie.uid}")
	private String cookieUid;

	@Value("${scraping.stq.cookie.privacy}")
	private String cookiePrivacy;

	@Value("${scraping.stq.cookie.cto-bundle}")
	private String cookieCtoBunde;

	@Value("${scraping.stq.cookie.cto-bidid}")
	private String cookieCtoBidid;

	@Value("${scraping.stq.cookie.cookie-uu}")
	private String cookieCookieUu;

	@Value("${scraping.stq.cookie.cookie-user}")
	private String cookieCookieUser;

	@Value("${scraping.stq.cookie.phpsessid}")
	private String cookiePhpsessid;

	@Value("${scraping.stq.cookie.fcnec}")
	private String cookieFcnec;

	@Value("${scraping.stq.cookie.fccdcf}")
	private String cookieFccdcf;

	private WebDriver driver;
	private WebDriverWait wait;

	private Map<String, String> defaultCookies = new HashMap<>();

	@PostConstruct
	private void initializeDriver() {
		setupDriver();

		// Przygotuj domyślne cookies
		defaultCookies.put("accept-cookies", "true");
		defaultCookies.put("language", "pl");
		defaultCookies.put("timezone", "Europe/Warsaw");

		ChromeOptions options = new ChromeOptions();

		// Opcje dla środowiska produkcyjnego
		options.addArguments("--headless"); // Bez GUI
		options.addArguments("--no-sandbox");
		options.addArguments("--disable-dev-shm-usage");
		options.addArguments("--disable-gpu");
		options.addArguments("--window-size=1920,1080");

		// User Agent jak prawdziwa przeglądarka
		options.addArguments("--user-agent=Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.7499.42 Safari/537.36");

		// Wyłączenie obrazków dla szybkości (opcjonalnie)
		options.addArguments("--disable-images");

		// Inicjalizacja drivera
		this.driver = new ChromeDriver(options);
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		// załadowanie strony po raz pierwszy - tak aby ustawić ciasteczka - tak by kolejne wywołania już szły z ciasteczkami
		setCookiesForSite();
	}

	private void setCookiesForSite() {
		Map<String, String> cookies = new HashMap<>();

		cookies.put("uid", cookieUid);
		cookies.put("privacy", cookiePrivacy);
		cookies.put("cto_bundle", cookieCtoBunde);
		cookies.put("cto_bidid", cookieCtoBidid);
		cookies.put("cookie_uu", cookieCookieUu);
		cookies.put("cookie_user", cookieCookieUser);
		cookies.put("PHPSESSID", cookiePhpsessid);
		cookies.put("FCNEC", cookieFcnec);
		cookies.put("FCCDCF", cookieFccdcf);

		addCookies(preloadCookiesUrl, cookies);
	}

	private void addCookies(String domain, Map<String, String> cookies) {
		// Najpierw przejdź na domenę
		driver.get("https://" + domain);

		// Dodaj cookies
		for (Map.Entry<String, String> entry : cookies.entrySet()) {
			Cookie cookie = new Cookie(entry.getKey(), entry.getValue());
			driver.manage().addCookie(cookie);
		}

		// Odśwież stronę żeby cookies zostały zastosowane
		driver.navigate().refresh();
	}

	@PreDestroy
	private void closeDriver() {
		if (driver != null) {
			driver.quit();
		}
	}

	@Override
	public Document scrapeArticlesListPageDoc(int page) {
		String url = urlStart + page;
		return scrapUrl(url);
	}

	@Override
	public Document scrapeArticleDoc(String url) {
		return scrapUrl(url);
	}

	private Document scrapUrl(String url) {
		try {
			// Przejdź na stronę
			getDriver().get(url);

			// Poczekaj na załadowanie treści (dostosuj selektor do rzeczywistej strony)
			getWait().until(
					ExpectedConditions.presenceOfElementLocated(By.cssSelector("body"))
			);

			// Dodatkowe oczekiwanie na JavaScript
			Thread.sleep(2000);

			// Pobierz wyrenderowany HTML
			String pageSource = getDriver().getPageSource();

			// Konwertuj do Jsoup Document
			return Jsoup.parse(pageSource);

		} catch (Exception e) {
			throw new RuntimeException("Błąd podczas pobierania strony: " + url, e);
		}
	}

	private void setupDriver() {
		if (chromeDriverPath != null && !chromeDriverPath.isBlank()) {
			setupDriverFromSystemPath();
		} else if (forcedDriverVersion != null && !forcedDriverVersion.isEmpty()) {
			setupDriverWithForcedVersion();
		} else {
			setupDriverWithOnlineVersionCheck();
		}
	}

	// Uzyj sterownika zainstalowanego w systemie (pakiet 'chromedriver' w ArchLinux jest
	// zawsze zsynchronizowany z wersja 'chromium'). Omija pobieranie przez WebDriverManager,
	// dzieki czemu nie trzeba recznie aktualizowac wersji po kazdej aktualizacji chromium.
	private void setupDriverFromSystemPath() {
		System.setProperty("webdriver.chrome.driver", chromeDriverPath);
	}

	private void setupDriverWithForcedVersion() {
		WebDriverManager.chromedriver().driverVersion(forcedDriverVersion).setup();
	}

	private void setupDriverWithOnlineVersionCheck() {
		// WebDriverManager automatycznie pobiera najnowszy ChromeDriver
		// - i cacheuje go w katalogu użytkownika tu: ~/.cache/selenium/chromedriver/linux64
		WebDriverManager.chromedriver().setup();
	}

	private WebDriver getDriver() {
		return driver;
	}

	private WebDriverWait getWait() {
		return wait;
	}
}

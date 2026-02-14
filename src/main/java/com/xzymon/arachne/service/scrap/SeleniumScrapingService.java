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

	@Value("${wdm.forcedDriverVersion}")
	private String forcedDriverVersion;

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

		cookies.put("uid", "pl5b6sgwq7y9p6cissmu18k4oh");
		cookies.put("privacy", "1763585835");
		cookies.put("cto_bundle", "D6VUUV9zNG9GSERYTXclMkJGNnlqcjJWNGZsMHZKQ0UlMkZDSzlabWxnYjV5JTJGaEVCMHpMSGdTQVdKOFRmbnZZa0lBcnQ1YngwOWhWdXdGbiUyQk9xcCUyQmQxWFZlQ3Y4ZHB5QTE4ZWVnUzdkMHB2VjRDZiUyQkJwakZKZ2hBZ0h5aUprR2tpT1BFT0tJcGhVN05xJTJCaiUyRkZTcVR0SVRUU2E0YSUyQkdOeE9lMktMMXg3RVBSNk02ZUZhJTJCUSUzRA");
		cookies.put("cto_bidid", "WaAEnl92akhNYUElMkZIc3Z5Q0hPaDJvTHU3TzE0cUd6OUVPcWE4TWNoRzglMkIlMkJrSHhRMGdyMkhjbGE0WlJxa3lONElqMUtDQ3VPOCUyQmtUajFZbktNYjZDYmtpY1NDbFdTNEV0SU1ESUYxUVBsajl0VnhnMFYlMkIyNW04UW1lMmdmUjRqdEM1YW8");
		cookies.put("cookie_uu", "251119000");
		cookies.put("cookie_user", "%3Fhai1dbln100%21B1110dd1300e%7Cusdjpy+%5Endq+%5Espx+chfeur+eurusd+eurgbp+eurjpy+usdsek+inrtjp.m+dx.f+inj.v+zrx.v+fnrsjp.m+usd_i+jpy_i+j6.f+d6.f+co2.e+sol.v+%5Edax+jpykrw+xrp.v+xmr.v+xlm.v+trx.v%7E00006enrka010250e600l0130g0");
		cookies.put("PHPSESSID", "2mmkga8pa0p3j8obp502lulo01");
		cookies.put("FCNEC", "%5B%5B%22AKsRol9ma7lD6D5uB4mOkExQLQahUMfctcwXLYvE29My_RKxzaUWnnwaDusD4ffeW2160FpJa0vf33n56TmvSX7rx2Q7gynTN0_AV7TGGRDOx6fZ15j4PsROJeSoDsyDS_ypOJup-bW_tQB8_k_H23gpOJdklLY16w%3D%3D%22%5D%5D");
		cookies.put("FCCDCF", "%5Bnull%2Cnull%2Cnull%2C%5B%22CQI2igAQI2igAEsACBPLBSFoAP_gAEPgAB5YINJD7C7FbSFCwH5zaLsAMAhHRsAAQoQAAASBAmABQAKQIAQCgkAQFASgBAACAAAAICRBIQIECAAAAUAAQAAAAAAEAAAAAAAIIAAAgAEAAAAIAAACAIAAEAAIAAAAEAAAmAgAAIIACAAAgAAAAAAAAAAAAAAAAgCAAAAAAAAAAAAAAAAAAQOhSD2F2K2kKFkPCmwXYAYBCujYAAhQgAAAkCBMACgAUgQAgFJIAgCIFAAAAAAAAAQEiCQAAQABAAAIACgAAAAAAIAAAAAAAQQAABAAIAAAAAAAAEAQAAIAAQAAAAIAABEhCAAQQAEAAAAAAAQAAAAAAAAAAABAAA.f-gAAAAAAAA%22%2C%222~70.89.93.108.122.149.196.236.259.311.313.323.358.415.449.486.494.495.540.574.609.864.981.1029.1048.1051.1095.1097.1126.1205.1276.1301.1365.1415.1449.1514.1570.1577.1598.1651.1716.1735.1753.1765.1870.1878.1889.1958.1960.2072.2253.2299.2373.2415.2506.2526.2531.2568.2571.2575.2624.2677.2778~dv.%22%2C%2253AD0110-2058-4F1C-AF18-BE8FBAF72CA9%22%5D%2Cnull%2Cnull%2C%5B%5B32%2C%22%5B%5C%22a2e892e3-a723-44be-a972-c3cfa039d8f1%5C%22%2C%5B1761760778%2C538000000%5D%5D%22%5D%5D%5D");
		//cookies.put("", "");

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
		if (forcedDriverVersion != null && !forcedDriverVersion.isEmpty()) {
			setupDriverWithForcedVersion();
		} else {
			setupDriverWithOnlineVersionCheck();
		}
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

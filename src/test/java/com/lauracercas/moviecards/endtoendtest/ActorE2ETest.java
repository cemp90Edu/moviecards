package com.lauracercas.moviecards.endtoendtest;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.LocalDate;

import static com.lauracercas.moviecards.util.Messages.NEW_ACTOR_TITLE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Autor: Laura Cercas Ramos
 * Proyecto: TFM Integración Continua con GitHub Actions
 * Fecha: 04/06/2024
 */
public class ActorE2ETest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--headless");
        options.addArguments("--window-size=1280,1024");

        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void testPageLoad() {
        driver.get("http://localhost:8089/actors/new");
        assertEquals("FichasPeliculasApp | Aplicación de gestión de fichas de películas", driver.getTitle());

        assertTrue(driver.findElement(By.id("name")).isDisplayed());
        assertTrue(driver.findElement(By.id("birthDate")).isDisplayed());
        assertTrue(driver.findElement(By.id("deathDate")).isDisplayed());
        assertEquals("date", driver.findElement(By.id("deathDate")).getAttribute("type"));
        assertNull(driver.findElement(By.id("deathDate")).getAttribute("required"));
        assertTrue(driver.findElement(By.id("country")).isDisplayed());

    }

    @Test
    public void testNewActorTitle() {
        driver.get("http://localhost:8089/actors/new");
        WebElement title = driver.findElement(By.className("title"));
        assertEquals(NEW_ACTOR_TITLE, title.getText());
    }

    @Test
    public void testListActors() {
        driver.get("http://localhost:8089/actors");
        WebElement title = driver.findElement(By.className("card-header"));
        assertEquals("Listado Actores", title.getText());

        WebElement table = driver.findElement(By.className("table-hover"));

        WebElement thead = table.findElement(By.tagName("thead"));
        assertTrue(thead.isDisplayed());

        WebElement headerRow = thead.findElement(By.tagName("tr"));
        assertEquals("Identificador", headerRow.findElements(By.tagName("th")).get(0).getText());
        assertEquals("Nombre", headerRow.findElements(By.tagName("th")).get(1).getText());
        assertEquals("Fecha Nacimiento", headerRow.findElements(By.tagName("th")).get(2).getText());
        assertEquals("Fecha Fallecimiento", headerRow.findElements(By.tagName("th")).get(3).getText());
        assertEquals("Pais", headerRow.findElements(By.tagName("th")).get(4).getText());
        assertEquals("Editar", headerRow.findElements(By.tagName("th")).get(5).getText());

    }

    @Test
    public void shouldRejectInvalidDeathDates() {
        driver.get("http://localhost:8089/actors/new");
        driver.findElement(By.id("name")).sendKeys("Actor de prueba");
        driver.findElement(By.id("country")).sendKeys("España");
        setDate("birthDate", "1980-01-02");
        setDate("deathDate", "1979-01-01");
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        assertTrue(new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(By.className("alert-danger"))).getText()
                .contains("anterior a la fecha de nacimiento"));

        setDate("deathDate", LocalDate.now().plusDays(1).toString());
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        assertTrue(new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(By.className("alert-danger"))).getText()
                .contains("posterior a hoy"));
    }

    private void setDate(String field, String value) {
        WebElement input = driver.findElement(By.id(field));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                        + " arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                input, value);
    }

}

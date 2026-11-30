package ru.netology.diploma.test;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.diploma.data.CardData;
import ru.netology.diploma.data.DataHelper;
import ru.netology.diploma.db.CreditRecord;
import ru.netology.diploma.db.DbHelper;
import ru.netology.diploma.db.PaymentRecord;
import ru.netology.diploma.page.PaymentPage;
import ru.netology.diploma.page.TourPage;

import java.sql.SQLException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class PurchaseTest {
    private TourPage tourPage;

    @BeforeAll
    static void configureAllure() {
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide()
                .screenshots(true)
                .savePageSource(true));
    }

    @BeforeEach
    void setUp() {
        tourPage = new TourPage();
        tourPage.open();
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }

    @Test
    void debitCardApprovedPaymentIsSavedToDatabase() throws SQLException, InterruptedException {
        CardData card = DataHelper.approvedCard();
        Set<String> knownIds = DbHelper.paymentIds();

        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(card).submit();
        paymentPage.shouldShowResult("Операция одобрена Банком.");

        PaymentRecord payment = DbHelper.waitForNewPayment(knownIds);
        assertNotNull(payment, "В payment_entity не появилась новая запись");
        assertEquals("APPROVED", payment.getStatus());
        assertEquals(4_500_000, payment.getAmount());
        assertFalse(DbHelper.hasCardDataColumns("payment_entity"), "В таблице платежей есть столбец с данными карты");
    }

    @Test
    void debitCardDeclinedPaymentIsSavedToDatabase() throws SQLException, InterruptedException {
        CardData card = DataHelper.declinedCard();
        Set<String> knownIds = DbHelper.paymentIds();

        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(card).submit();
        paymentPage.shouldShowResult("Ошибка! Банк отказал в проведении операции.");

        PaymentRecord payment = DbHelper.waitForNewPayment(knownIds);
        assertNotNull(payment, "Отказанный платёж отсутствует в payment_entity");
        assertEquals("DECLINED", payment.getStatus());
        assertEquals(4_500_000, payment.getAmount());
        assertFalse(DbHelper.hasCardDataColumns("payment_entity"), "В таблице платежей есть столбец с данными карты");
    }

    @Test
    void creditApprovedRequestIsSavedToDatabase() throws SQLException, InterruptedException {
        CardData card = DataHelper.approvedCard();
        Set<String> knownIds = DbHelper.creditIds();

        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(card).submit();
        paymentPage.shouldShowResult("Операция одобрена Банком.");

        CreditRecord credit = DbHelper.waitForNewCredit(knownIds);
        assertNotNull(credit, "В credit_request_entity не появилась новая запись");
        assertEquals("APPROVED", credit.getStatus());
        assertFalse(DbHelper.hasCardDataColumns("credit_request_entity"), "В таблице кредитных заявок есть столбец с данными карты");
    }

    @Test
    void creditDeclinedRequestIsSavedToDatabase() throws SQLException, InterruptedException {
        CardData card = DataHelper.declinedCard();
        Set<String> knownIds = DbHelper.creditIds();

        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(card).submit();
        paymentPage.shouldShowResult("Ошибка! Банк отказал в проведении операции.");

        CreditRecord credit = DbHelper.waitForNewCredit(knownIds);
        assertNotNull(credit, "Отказанная заявка отсутствует в credit_request_entity");
        assertEquals("DECLINED", credit.getStatus());
        assertFalse(DbHelper.hasCardDataColumns("credit_request_entity"), "В таблице кредитных заявок есть столбец с данными карты");
    }
}

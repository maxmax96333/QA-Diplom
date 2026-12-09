package ru.netology.diploma.test;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.diploma.data.DataHelper;
import ru.netology.diploma.db.CreditRecord;
import ru.netology.diploma.db.DbHelper;
import ru.netology.diploma.db.PaymentRecord;
import ru.netology.diploma.page.PaymentPage;
import ru.netology.diploma.page.TourPage;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class PaymentValidationTest {
    private TourPage tourPage;
    private Set<String> paymentIdsBefore;
    private Set<String> creditIdsBefore;

    @BeforeAll
    static void configureAllure() {
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide()
                .screenshots(true)
                .savePageSource(true));
    }

    @BeforeEach
    void setUp() {
        tourPage = new TourPage();
        paymentIdsBefore = DbHelper.paymentIds();
        creditIdsBefore = DbHelper.creditIds();
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }

    @Test
    void debitRejectsUnknownCard() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.unknownCard()).submit();
        paymentPage.shouldShowResult("Ошибка");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "Отклоненная карта не должна создавать запись в payment_entity");
    }

    @Test
    void debitRejectsShortCardNumber() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.shortNumberCard()).submit();
        paymentPage.shouldShowValidationMessage("Номер карты", "Неверный формат");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsLettersInMonth() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.lettersInMonthCard()).submit();
        paymentPage.shouldShowValidationMessage("Месяц", "Неверный формат");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsMonthThirteen() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.invalidMonthCard()).submit();
        paymentPage.shouldShowValidationMessage("Месяц", "Неверно указан срок действия карты");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsExpiredCard() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.expiredCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Истёк срок действия карты");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsLettersInYear() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.lettersInYearCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Неверный формат");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsFarFutureExpiration() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.farFutureCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Неверно указан срок действия карты");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsCyrillicHolder() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.cyrillicHolderCard()).submit();
        paymentPage.shouldShowValidationMessage("Владелец", "Неверный формат");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsNumericHolder() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.numericHolderCard()).submit();
        paymentPage.shouldShowValidationMessage("Владелец", "Неверный формат");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsShortHolder() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.shortHolderCard()).submit();
        paymentPage.shouldShowValidationMessage("Владелец", "Неверный формат");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsLettersInCvc() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.lettersInCvcCard()).submit();
        paymentPage.shouldShowValidationMessage("CVC/CVV", "Неверный формат");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsShortCvc() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.shortCvcCard()).submit();
        paymentPage.shouldShowValidationMessage("CVC/CVV", "Неверный формат");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRequiresCardNumber() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.emptyNumberCard()).submit();
        paymentPage.shouldShowValidationMessage("Номер карты", "Поле обязательно для заполнения");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRequiresMonth() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.emptyMonthCard()).submit();
        paymentPage.shouldShowValidationMessage("Месяц", "Поле обязательно для заполнения");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRequiresYear() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.emptyYearCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Поле обязательно для заполнения");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRequiresHolder() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.emptyHolderCard()).submit();
        paymentPage.shouldShowValidationMessage("Владелец", "Поле обязательно для заполнения");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRequiresCvc() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.emptyCvcCard()).submit();
        paymentPage.shouldShowValidationMessage("CVC/CVV", "Поле обязательно для заполнения");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsAllZeroCardNumber() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.zeroNumberCard()).submit();
        paymentPage.shouldShowResult("Ошибка");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "Отклоненная карта не должна создавать запись в payment_entity");
    }

    @Test
    void debitRejectsMonthZero() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.zeroMonthCard()).submit();
        paymentPage.shouldShowValidationMessage("Месяц", "Неверно указан срок действия карты");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitRejectsYearZero() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.zeroYearCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Истёк срок действия карты");
        assertEquals(paymentIdsBefore, DbHelper.paymentIds(),
                "При ошибке валидации запись в payment_entity не должна создаваться");
    }

    @Test
    void debitAcceptsThreeZeroCvc() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить");
        paymentPage.fillCard(DataHelper.zeroCvcCard()).submit();
        paymentPage.shouldShowResult("Операция одобрена Банком.");
        PaymentRecord payment = DbHelper.waitForNewPayment(paymentIdsBefore);
        assertNotNull(payment, "Одобренный платёж не появился в базе");
        assertEquals("APPROVED", payment.getStatus());
        assertEquals(4_500_000, payment.getAmount());
        assertFalse(DbHelper.hasCardDataColumns("payment_entity"));
    }

    @Test
    void creditRejectsUnknownCard() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.unknownCard()).submit();
        paymentPage.shouldShowResult("Ошибка");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "Отклоненная карта не должна создавать запись в credit_request_entity");
    }

    @Test
    void creditRejectsShortCardNumber() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.shortNumberCard()).submit();
        paymentPage.shouldShowValidationMessage("Номер карты", "Неверный формат");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsLettersInMonth() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.lettersInMonthCard()).submit();
        paymentPage.shouldShowValidationMessage("Месяц", "Неверный формат");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsMonthThirteen() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.invalidMonthCard()).submit();
        paymentPage.shouldShowValidationMessage("Месяц", "Неверно указан срок действия карты");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsExpiredCard() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.expiredCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Истёк срок действия карты");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsLettersInYear() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.lettersInYearCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Неверный формат");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsFarFutureExpiration() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.farFutureCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Неверно указан срок действия карты");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsCyrillicHolder() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.cyrillicHolderCard()).submit();
        paymentPage.shouldShowValidationMessage("Владелец", "Неверный формат");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsNumericHolder() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.numericHolderCard()).submit();
        paymentPage.shouldShowValidationMessage("Владелец", "Неверный формат");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsShortHolder() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.shortHolderCard()).submit();
        paymentPage.shouldShowValidationMessage("Владелец", "Неверный формат");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsLettersInCvc() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.lettersInCvcCard()).submit();
        paymentPage.shouldShowValidationMessage("CVC/CVV", "Неверный формат");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsShortCvc() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.shortCvcCard()).submit();
        paymentPage.shouldShowValidationMessage("CVC/CVV", "Неверный формат");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRequiresCardNumber() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.emptyNumberCard()).submit();
        paymentPage.shouldShowValidationMessage("Номер карты", "Поле обязательно для заполнения");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRequiresMonth() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.emptyMonthCard()).submit();
        paymentPage.shouldShowValidationMessage("Месяц", "Поле обязательно для заполнения");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRequiresYear() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.emptyYearCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Поле обязательно для заполнения");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRequiresHolder() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.emptyHolderCard()).submit();
        paymentPage.shouldShowValidationMessage("Владелец", "Поле обязательно для заполнения");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRequiresCvc() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.emptyCvcCard()).submit();
        paymentPage.shouldShowValidationMessage("CVC/CVV", "Поле обязательно для заполнения");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsAllZeroCardNumber() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.zeroNumberCard()).submit();
        paymentPage.shouldShowResult("Ошибка");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "Отклоненная карта не должна создавать запись в credit_request_entity");
    }

    @Test
    void creditRejectsMonthZero() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.zeroMonthCard()).submit();
        paymentPage.shouldShowValidationMessage("Месяц", "Неверно указан срок действия карты");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditRejectsYearZero() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.zeroYearCard()).submit();
        paymentPage.shouldShowValidationMessage("Год", "Истёк срок действия карты");
        assertEquals(creditIdsBefore, DbHelper.creditIds(),
                "При ошибке валидации запись в credit_request_entity не должна создаваться");
    }

    @Test
    void creditAcceptsThreeZeroCvc() {
        PaymentPage paymentPage = tourPage.choosePaymentMethod("Купить в кредит");
        paymentPage.fillCard(DataHelper.zeroCvcCard()).submit();
        paymentPage.shouldShowResult("Операция одобрена Банком.");
        CreditRecord credit = DbHelper.waitForNewCredit(creditIdsBefore);
        assertNotNull(credit, "Одобренная кредитная заявка не появилась в базе");
        assertEquals("APPROVED", credit.getStatus());
        assertFalse(DbHelper.hasCardDataColumns("credit_request_entity"));
    }
}


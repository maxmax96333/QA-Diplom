package ru.netology.diploma.test;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.netology.diploma.data.CardData;
import ru.netology.diploma.data.DataHelper;
import ru.netology.diploma.db.CreditRecord;
import ru.netology.diploma.db.DbHelper;
import ru.netology.diploma.db.PaymentRecord;
import ru.netology.diploma.page.PaymentPage;
import ru.netology.diploma.page.TourPage;

import java.sql.SQLException;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class PaymentValidationTest {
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

    @ParameterizedTest(name = "Дебетовая форма: {0}")
    @MethodSource("validationCases")
    void debitPaymentFormHandlesEachInputCaseSeparately(ValidationCase testCase)
            throws SQLException, InterruptedException {
        verifyCase(testCase, "Купить", false);
    }

    @ParameterizedTest(name = "Кредитная форма: {0}")
    @MethodSource("validationCases")
    void creditPaymentFormHandlesEachInputCaseSeparately(ValidationCase testCase)
            throws SQLException, InterruptedException {
        verifyCase(testCase, "Купить в кредит", true);
    }

    private void verifyCase(ValidationCase testCase, String purchaseMethod, boolean credit)
            throws SQLException, InterruptedException {
        Set<String> existingIds = credit ? DbHelper.creditIds() : DbHelper.paymentIds();
        PaymentPage paymentPage = tourPage.choosePaymentMethod(purchaseMethod);
        paymentPage.fillCard(testCase.card).submit();

        if (testCase.expectedResult == ExpectedResult.FORM_VALIDATION_ERROR) {
            paymentPage.shouldShowValidationMessage(testCase.expectedMessage);
            Set<String> currentIds = credit ? DbHelper.creditIds() : DbHelper.paymentIds();
            assertEquals(existingIds, currentIds,
                    "При некорректных данных запись в базе не должна создаваться");
            return;
        }

        if (testCase.expectedResult == ExpectedResult.BANK_ERROR) {
            paymentPage.shouldShowResult(testCase.expectedMessage);
            Set<String> currentIds = credit ? DbHelper.creditIds() : DbHelper.paymentIds();
            assertEquals(existingIds, currentIds,
                    "При ответе симулятора с ошибкой запись операции создаваться не должна");
            return;
        }

        paymentPage.shouldShowResult(testCase.expectedMessage);
        if (credit) {
            CreditRecord record = DbHelper.waitForNewCredit(existingIds);
            assertNotNull(record, "Одобренная кредитная заявка не появилась в базе");
            assertEquals("APPROVED", record.getStatus());
            assertFalse(DbHelper.hasCardDataColumns("credit_request_entity"));
        } else {
            PaymentRecord record = DbHelper.waitForNewPayment(existingIds);
            assertNotNull(record, "Одобренный платёж не появился в базе");
            assertEquals("APPROVED", record.getStatus());
            assertEquals(4_500_000, record.getAmount());
            assertFalse(DbHelper.hasCardDataColumns("payment_entity"));
        }
    }

    private static Stream<Arguments> validationCases() {
        CardData valid = DataHelper.approvedCard();
        CardData previousDate = DataHelper.cardWithExpirationOffset(valid, -1);
        CardData dateBeyondSixYears = DataHelper.cardWithExpirationOffset(valid, 84);

        return Stream.of(
                Arguments.of(new ValidationCase("неизвестная карта", card("4111 1111 1111 1111", valid), ExpectedResult.BANK_ERROR, "Ошибка")),
                invalid("номер карты короче 16 цифр", card("4444 4444 4444 441", valid), "Неверный формат"),
                invalid("буквы в месяце", card(valid.getNumber(), "AA", valid.getYear(), valid.getHolder(), valid.getCvc()), "Неверный формат"),
                invalid("месяц 13", card(valid.getNumber(), "13", valid.getYear(), valid.getHolder(), valid.getCvc()), "Неверно указан срок действия карты"),
                invalid("срок действия истёк", previousDate, "Истёк срок действия карты"),
                invalid("буквы в годе", card(valid.getNumber(), valid.getMonth(), "AA", valid.getHolder(), valid.getCvc()), "Неверный формат"),
                invalid("срок действия более чем через шесть лет", dateBeyondSixYears, "Неверно указан срок действия карты"),
                invalid("имя владельца кириллицей", card(valid.getNumber(), valid.getMonth(), valid.getYear(), "ИВАН ИВАНОВ", valid.getCvc()), "Неверный формат"),
                invalid("цифры в имени владельца", card(valid.getNumber(), valid.getMonth(), valid.getYear(), "IVAN 123", valid.getCvc()), "Неверный формат"),
                invalid("короткое имя владельца", card(valid.getNumber(), valid.getMonth(), valid.getYear(), "A", valid.getCvc()), "Неверный формат"),
                invalid("буквы в коде безопасности", card(valid.getNumber(), valid.getMonth(), valid.getYear(), valid.getHolder(), "ABC"), "Неверный формат"),
                invalid("короткий код безопасности", card(valid.getNumber(), valid.getMonth(), valid.getYear(), valid.getHolder(), "12"), "Неверный формат"),
                invalid("пустой номер карты", card("", valid), "Поле обязательно для заполнения"),
                invalid("пустой месяц", card(valid.getNumber(), "", valid.getYear(), valid.getHolder(), valid.getCvc()), "Поле обязательно для заполнения"),
                invalid("пустой год", card(valid.getNumber(), valid.getMonth(), "", valid.getHolder(), valid.getCvc()), "Поле обязательно для заполнения"),
                invalid("пустое имя владельца", card(valid.getNumber(), valid.getMonth(), valid.getYear(), "", valid.getCvc()), "Поле обязательно для заполнения"),
                invalid("пустой код безопасности", card(valid.getNumber(), valid.getMonth(), valid.getYear(), valid.getHolder(), ""), "Поле обязательно для заполнения"),
                Arguments.of(new ValidationCase("номер карты из нулей", card("0000 0000 0000 0000", valid), ExpectedResult.BANK_ERROR, "Ошибка")),
                invalid("месяц 00", card(valid.getNumber(), "00", valid.getYear(), valid.getHolder(), valid.getCvc()), "Неверно указан срок действия карты"),
                invalid("год 00", card(valid.getNumber(), valid.getMonth(), "00", valid.getHolder(), valid.getCvc()), "Истёк срок действия карты"),
                Arguments.of(new ValidationCase("код безопасности 000", card(valid.getNumber(), valid.getMonth(), valid.getYear(), valid.getHolder(), "000"), ExpectedResult.APPROVED, "Операция одобрена Банком."))
        );
    }

    private static CardData card(String number, CardData valid) {
        return DataHelper.cardWith(number, valid.getMonth(), valid.getYear(), valid.getHolder(), valid.getCvc());
    }

    private static CardData card(String number, String month, String year, String holder, String cvc) {
        return DataHelper.cardWith(number, month, year, holder, cvc);
    }

    private static Arguments invalid(String name, CardData card, String expectedMessage) {
        return Arguments.of(new ValidationCase(name, card, ExpectedResult.FORM_VALIDATION_ERROR, expectedMessage));
    }

    private enum ExpectedResult {
        FORM_VALIDATION_ERROR,
        BANK_ERROR,
        APPROVED
    }

    private static class ValidationCase {
        private final String name;
        private final CardData card;
        private final ExpectedResult expectedResult;
        private final String expectedMessage;

        private ValidationCase(String name, CardData card, ExpectedResult expectedResult, String expectedMessage) {
            this.name = name;
            this.card = card;
            this.expectedResult = expectedResult;
            this.expectedMessage = expectedMessage;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}

package ru.netology.diploma.page;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.netology.diploma.data.CardData;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class PaymentPage {
    private final SelenideElement notification = $(".notification_visible");

    @Step("Заполнить данные банковской карты")
    public PaymentPage fillCard(CardData card) {
        $("input[placeholder='0000 0000 0000 0000']").setValue(card.getNumber());
        $("input[placeholder='08']").setValue(card.getMonth());
        $("input[placeholder='22']").setValue(card.getYear());
        $$(".input").findBy(text("Владелец")).$("input").setValue(card.getHolder());
        $("input[placeholder='999']").setValue(card.getCvc());
        return this;
    }

    @Step("Отправить данные карты")
    public void submit() {
        $(byText("Продолжить")).shouldBe(visible).click();
    }

    @Step("Проверить сообщение с результатом операции")
    public void shouldShowResult(String expectedMessage) {
        notification.shouldBe(visible, Duration.ofSeconds(15))
                .shouldHave(text(expectedMessage), Duration.ofSeconds(15));
    }

    @Step("Проверить сообщение о некорректных данных формы")
    public void shouldShowValidationMessage(String fieldLabel, String expectedMessage) {
        $$(".input").findBy(text(fieldLabel)).$(".input__sub")
                .shouldBe(visible)
                .shouldHave(text(expectedMessage));
    }
}

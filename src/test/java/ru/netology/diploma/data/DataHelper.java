package ru.netology.diploma.data;

import com.github.javafaker.Faker;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class DataHelper {
    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MM");
    private static final DateTimeFormatter YEAR_FORMAT = DateTimeFormatter.ofPattern("yy");

    private DataHelper() {
    }

    public static CardData approvedCard() {
        return createCard("4444 4444 4444 4441");
    }

    public static CardData declinedCard() {
        return createCard("4444 4444 4444 4442");
    }

    public static CardData cardWith(String number, String month, String year, String holder, String cvc) {
        return new CardData(number, month, year, holder, cvc);
    }

    public static CardData cardWithExpirationOffset(CardData card, long monthsFromNow) {
        LocalDate expirationDate = LocalDate.now().plusMonths(monthsFromNow);
        return new CardData(
                card.getNumber(),
                expirationDate.format(MONTH_FORMAT),
                expirationDate.format(YEAR_FORMAT),
                card.getHolder(),
                card.getCvc()
        );
    }

    private static CardData createCard(String number) {
        LocalDate expirationDate = LocalDate.now().plusYears(1);
        String holder = randomHolder();
        String cvc = String.valueOf(FAKER.number().numberBetween(100, 1000));
        return new CardData(
                number,
                expirationDate.format(MONTH_FORMAT),
                expirationDate.format(YEAR_FORMAT),
                holder,
                cvc
        );
    }

    private static String randomHolder() {
        String firstName = FAKER.name().firstName().replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ENGLISH);
        String lastName = FAKER.name().lastName().replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ENGLISH);
        return firstName + " " + lastName;
    }
}

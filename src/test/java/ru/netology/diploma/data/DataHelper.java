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

    public static CardData unknownCard() {
        return withNumber(approvedCard(), "4111 1111 1111 1111");
    }

    public static CardData shortNumberCard() {
        return withNumber(approvedCard(), "4444 4444 4444 441");
    }

    public static CardData lettersInMonthCard() {
        return withMonth(approvedCard(), "AA");
    }

    public static CardData invalidMonthCard() {
        return withMonth(approvedCard(), "13");
    }

    public static CardData expiredCard() {
        return withExpirationOffset(approvedCard(), -1);
    }

    public static CardData lettersInYearCard() {
        return withYear(approvedCard(), "AA");
    }

    public static CardData farFutureCard() {
        return withExpirationOffset(approvedCard(), 84);
    }

    public static CardData cyrillicHolderCard() {
        return withHolder(approvedCard(), "ИВАН ИВАНОВ");
    }

    public static CardData numericHolderCard() {
        return withHolder(approvedCard(), "IVAN 123");
    }

    public static CardData shortHolderCard() {
        return withHolder(approvedCard(), "A");
    }

    public static CardData lettersInCvcCard() {
        return withCvc(approvedCard(), "ABC");
    }

    public static CardData shortCvcCard() {
        return withCvc(approvedCard(), "12");
    }

    public static CardData emptyNumberCard() {
        return withNumber(approvedCard(), "");
    }

    public static CardData emptyMonthCard() {
        return withMonth(approvedCard(), "");
    }

    public static CardData emptyYearCard() {
        return withYear(approvedCard(), "");
    }

    public static CardData emptyHolderCard() {
        return withHolder(approvedCard(), "");
    }

    public static CardData emptyCvcCard() {
        return withCvc(approvedCard(), "");
    }

    public static CardData zeroNumberCard() {
        return withNumber(approvedCard(), "0000 0000 0000 0000");
    }

    public static CardData zeroMonthCard() {
        return withMonth(approvedCard(), "00");
    }

    public static CardData zeroYearCard() {
        return withYear(approvedCard(), "00");
    }

    public static CardData zeroCvcCard() {
        return withCvc(approvedCard(), "000");
    }

    private static CardData createCard(String number) {
        LocalDate expirationDate = LocalDate.now().plusYears(1);
        return new CardData(
                number,
                expirationDate.format(MONTH_FORMAT),
                expirationDate.format(YEAR_FORMAT),
                randomHolder(),
                String.valueOf(FAKER.number().numberBetween(100, 1000))
        );
    }

    private static CardData withExpirationOffset(CardData card, long monthsFromNow) {
        LocalDate expirationDate = LocalDate.now().plusMonths(monthsFromNow);
        return new CardData(
                card.getNumber(),
                expirationDate.format(MONTH_FORMAT),
                expirationDate.format(YEAR_FORMAT),
                card.getHolder(),
                card.getCvc()
        );
    }

    private static CardData withNumber(CardData card, String number) {
        return new CardData(number, card.getMonth(), card.getYear(), card.getHolder(), card.getCvc());
    }

    private static CardData withMonth(CardData card, String month) {
        return new CardData(card.getNumber(), month, card.getYear(), card.getHolder(), card.getCvc());
    }

    private static CardData withYear(CardData card, String year) {
        return new CardData(card.getNumber(), card.getMonth(), year, card.getHolder(), card.getCvc());
    }

    private static CardData withHolder(CardData card, String holder) {
        return new CardData(card.getNumber(), card.getMonth(), card.getYear(), holder, card.getCvc());
    }

    private static CardData withCvc(CardData card, String cvc) {
        return new CardData(card.getNumber(), card.getMonth(), card.getYear(), card.getHolder(), cvc);
    }

    private static String randomHolder() {
        String firstName = FAKER.name().firstName().replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ENGLISH);
        String lastName = FAKER.name().lastName().replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ENGLISH);
        return firstName + " " + lastName;
    }
}

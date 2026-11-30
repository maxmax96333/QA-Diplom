package ru.netology.diploma.data;

import lombok.Value;

@Value
public class CardData {
    String number;
    String month;
    String year;
    String holder;
    String cvc;
}

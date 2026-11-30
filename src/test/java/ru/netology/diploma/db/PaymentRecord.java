package ru.netology.diploma.db;

import lombok.Value;

@Value
public class PaymentRecord {
    String id;
    String status;
    int amount;
}

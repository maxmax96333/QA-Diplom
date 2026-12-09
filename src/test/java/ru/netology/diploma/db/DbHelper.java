package ru.netology.diploma.db;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ColumnListHandler;
import org.apache.commons.dbutils.handlers.MapListHandler;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DbHelper {
    private static final String PAYMENT_TABLE = "payment_entity";
    private static final String CREDIT_TABLE = "credit_request_entity";
    private static final QueryRunner QUERY_RUNNER = new QueryRunner();

    private DbHelper() {
    }

    public static Set<String> paymentIds() {
        try {
            return idsFrom(PAYMENT_TABLE);
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось получить идентификаторы платежей", e);
        }
    }

    public static Set<String> creditIds() {
        try {
            return idsFrom(CREDIT_TABLE);
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось получить идентификаторы кредитных заявок", e);
        }
    }

    public static boolean hasCardDataColumns(String table) {
        if (!PAYMENT_TABLE.equals(table) && !CREDIT_TABLE.equals(table)) {
            throw new IllegalArgumentException("Unsupported table: " + table);
        }

        try (Connection connection = connect()) {
            DatabaseMetaData metadata = connection.getMetaData();
            try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, table, "%")) {
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME").toLowerCase();
                    if (columnName.contains("card") || columnName.contains("cvc") || columnName.contains("cvv")) {
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось проверить структуру таблицы " + table, e);
        }
        return false;
    }

    public static PaymentRecord waitForNewPayment(Set<String> knownIds) {
        Instant deadline = Instant.now().plus(Duration.ofSeconds(12));
        try {
            while (Instant.now().isBefore(deadline)) {
                PaymentRecord record = findNewPayment(knownIds);
                if (record != null) {
                    return record;
                }
                Thread.sleep(300);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось найти новый платеж", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Ожидание нового платежа прервано", e);
        }
        return null;
    }

    public static CreditRecord waitForNewCredit(Set<String> knownIds) {
        Instant deadline = Instant.now().plus(Duration.ofSeconds(12));
        try {
            while (Instant.now().isBefore(deadline)) {
                CreditRecord record = findNewCredit(knownIds);
                if (record != null) {
                    return record;
                }
                Thread.sleep(300);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось найти новую кредитную заявку", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Ожидание новой кредитной заявки прервано", e);
        }
        return null;
    }

    private static Set<String> idsFrom(String table) throws SQLException {
        List<Object> values;
        try (Connection connection = connect()) {
            values = QUERY_RUNNER.query(connection, "SELECT id FROM " + table, new ColumnListHandler<>("id"));
        }
        Set<String> ids = new HashSet<>();
        for (Object value : values) {
            ids.add(String.valueOf(value));
        }
        return ids;
    }

    private static PaymentRecord findNewPayment(Set<String> knownIds) throws SQLException {
        String sql = "SELECT id, status, amount FROM payment_entity ORDER BY created DESC";
        try (Connection connection = connect()) {
            List<Map<String, Object>> rows = QUERY_RUNNER.query(connection, sql, new MapListHandler());
            for (Map<String, Object> row : rows) {
                String id = String.valueOf(row.get("id"));
                if (!knownIds.contains(id)) {
                    Number amount = (Number) row.get("amount");
                    return new PaymentRecord(id, String.valueOf(row.get("status")), amount.intValue());
                }
            }
        }
        return null;
    }

    private static CreditRecord findNewCredit(Set<String> knownIds) throws SQLException {
        String sql = "SELECT id, status FROM credit_request_entity ORDER BY created DESC";
        try (Connection connection = connect()) {
            List<Map<String, Object>> rows = QUERY_RUNNER.query(connection, sql, new MapListHandler());
            for (Map<String, Object> row : rows) {
                String id = String.valueOf(row.get("id"));
                if (!knownIds.contains(id)) {
                    return new CreditRecord(id, String.valueOf(row.get("status")));
                }
            }
        }
        return null;
    }

    private static Connection connect() throws SQLException {
        String url = System.getProperty("db.url", "jdbc:mysql://localhost:13306/app");
        String user = System.getProperty("db.user", "app");
        String password = System.getProperty("db.password", "pass");
        return DriverManager.getConnection(url, user, password);
    }
}

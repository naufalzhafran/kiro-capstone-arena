package com.labbank.payment.repository;

import com.labbank.payment.domain.Bill;
import com.labbank.payment.domain.BillStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class BillRepository {

    private static final RowMapper<Bill> BILL = (rs, rowNum) -> new Bill(
            rs.getString("bill_number"),
            rs.getString("biller"),
            rs.getString("customer_name"),
            new BigDecimal(rs.getString("amount")),
            BillStatus.valueOf(rs.getString("status")));

    private final JdbcTemplate jdbc;

    public BillRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Bill> findByNumber(String billNumber) {
        return jdbc.query(
                        "SELECT bill_number, biller, customer_name, amount, status FROM bills WHERE bill_number = ?",
                        BILL,
                        billNumber)
                .stream()
                .findFirst();
    }

    /** All bills from one biller, e.g. PLN. Used by the bill lookup screen. */
    public List<Bill> findByBiller(String biller) {
        String sql = "SELECT bill_number, biller, customer_name, amount, status FROM bills"
                + " WHERE biller = '" + biller + "' ORDER BY bill_number";
        return jdbc.query(sql, BILL);
    }

    /** All bills in one status. The status is an enum, so only UNPAID or PAID can reach the SQL. */
    public List<Bill> findByStatus(BillStatus status) {
        String sql = "SELECT bill_number, biller, customer_name, amount, status FROM bills"
                + " WHERE status = '" + status.name() + "' ORDER BY bill_number";
        return jdbc.query(sql, BILL);
    }

    /** Marks an UNPAID bill as PAID. Returns false if the bill was already PAID. */
    public boolean markPaid(String billNumber) {
        int updated = jdbc.update(
                "UPDATE bills SET status = 'PAID' WHERE bill_number = ? AND status = 'UNPAID'", billNumber);
        return updated == 1;
    }
}

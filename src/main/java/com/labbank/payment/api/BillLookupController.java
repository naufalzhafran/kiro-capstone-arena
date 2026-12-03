package com.labbank.payment.api;

import com.labbank.payment.domain.Bill;
import com.labbank.payment.domain.BillStatus;
import com.labbank.payment.repository.BillRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bills")
public class BillLookupController {

    private final BillRepository bills;

    public BillLookupController(BillRepository bills) {
        this.bills = bills;
    }

    @GetMapping
    public List<Bill> byBiller(@RequestParam String biller) {
        return bills.findByBiller(biller);
    }

    @GetMapping("/by-status")
    public List<Bill> byStatus(@RequestParam BillStatus status) {
        return bills.findByStatus(status);
    }
}

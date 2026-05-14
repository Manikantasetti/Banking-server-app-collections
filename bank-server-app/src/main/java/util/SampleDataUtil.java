package util;

import models.Account;
import models.Customer;

import java.util.ArrayList;
import java.util.List;

public class SampleDataUtil {

    /** Creates 10 accounts: 100001..100010 (digits only) */
    public static List<Account> createSampleAccounts() {
        List<Account> accounts = new ArrayList<>();

        // Start from 100001 to 100010
        int start = 100001;
        for (int i = 0; i < 10; i++) {
            String accountId = String.valueOf(start + i); // digits only
            Customer customer = new Customer(
                    "CUST" + (i + 1),
                    "User " + (i + 1)
            );
            Account account = new Account(
                    accountId,
                    customer,
                    500.0
            );
            accounts.add(account);
        }
        return accounts;
    }
}
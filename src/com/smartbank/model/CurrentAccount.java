package com.smartbank.model;

import java.math.BigDecimal;

public class CurrentAccount extends Account{
	private static final BigDecimal OVERDRAFT_LIMIT = new BigDecimal("10000.00");
    public CurrentAccount(String accNo, int custId, BigDecimal opening) {
        super(accNo, custId, AccountType.CURRENT, opening);
    }
    @Override
    protected boolean canWithdraw(BigDecimal amount) {
        return getBalance().subtract(amount).compareTo(OVERDRAFT_LIMIT.negate()) >= 0;
    }

}

package com.smartbank.model;

import java.math.BigDecimal;

public class SavingsAccount extends Account {
	 private static final BigDecimal MIN_BALANCE = new BigDecimal("500.00");
	    public SavingsAccount(String accNo, int custId, BigDecimal opening) {
	        super(accNo, custId, AccountType.SAVINGS, opening);
	    }
	    @Override
	    protected boolean canWithdraw(BigDecimal amount) {
	        return getBalance().subtract(amount).compareTo(MIN_BALANCE) >= 0;
	    }

}

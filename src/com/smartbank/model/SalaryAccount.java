package com.smartbank.model;

import java.math.BigDecimal;

public class SalaryAccount extends Account {
	 public SalaryAccount(String accNo, int custId, BigDecimal opening) {
	        super(accNo, custId, AccountType.SALARY, opening);
	    }
	    @Override
	    protected boolean canWithdraw(BigDecimal amount) {
	        return getBalance().subtract(amount).compareTo(BigDecimal.ZERO) >= 0;
	    }
}

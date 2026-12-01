package com.smartbank.model;

public record User(String username, String password, Role role, Integer customerId) {

}

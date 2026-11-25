package vn.carstore.model;import java.io.Serializable;
public record CustomerSession(int accountId,int customerId,String fullName,String email) implements Serializable{}

package vn.carstore.model;
import java.time.LocalDateTime;
public record VehicleReview(String customerName,int rating,String comment,LocalDateTime updatedAt){public String getCustomerName(){return customerName;}public int getRating(){return rating;}public String getComment(){return comment;}public LocalDateTime getUpdatedAt(){return updatedAt;}}

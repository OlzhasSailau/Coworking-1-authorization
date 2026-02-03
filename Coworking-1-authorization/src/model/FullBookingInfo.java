package model;

import java.time.LocalDateTime;

public class FullBookingInfo {

    private int bookingId;
    private String userName;

    private String workspaceName;
    private double hourlyRate;

    private String categoryTitle;

    private double totalPrice;
    private LocalDateTime bookingDate;

    public FullBookingInfo(
            int bookingId,
            String userName,
            String workspaceName,
            double hourlyRate,
            String categoryTitle,
            double totalPrice,
            LocalDateTime bookingDate
    ) {
        this.bookingId = bookingId;
        this.userName = userName;
        this.workspaceName = workspaceName;
        this.hourlyRate = hourlyRate;
        this.categoryTitle = categoryTitle;
        this.totalPrice = totalPrice;
        this.bookingDate = bookingDate;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getUserName() {
        return userName;
    }

    public String getWorkspaceName() {
        return workspaceName;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public String getCategoryTitle() {
        return categoryTitle;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }
}

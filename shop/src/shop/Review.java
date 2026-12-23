package shop;

import java.time.LocalDateTime;

public class Review {
    private long reviewId;
    private long productId;
    private long customerId;
    private double rating; // 1..5
    private String comment;
    private LocalDateTime reviewDate;

    public Review(long reviewId, long productId, long customerId,
                  double rating, String comment, LocalDateTime reviewDate) {
        this.reviewId = reviewId;
        this.productId = productId;
        this.customerId = customerId;
        this.rating = rating;
        this.comment = comment;
        this.reviewDate = reviewDate;
    }

    public long getReviewId() { return reviewId; }
    public long getProductId() { return productId; }
    public long getCustomerId() { return customerId; }
    public double getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getReviewDate() { return reviewDate; }

    @Override
    public String toString() {
        return "Review{" + reviewId + ", product=" + productId + ", rating=" + rating + "}";
    }
}
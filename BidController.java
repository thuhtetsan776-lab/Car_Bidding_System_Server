package controllers;

import models.Bid;
import services.BidService;

import java.util.List;
import java.util.Optional;

public class BidController {
    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    // Place a bid
    public String placeBid(String auctionId, String buyerId, double amount) {
        Bid newBid = new Bid();
        newBid.setAuctionId(auctionId);
        newBid.setBuyerId(buyerId);
        newBid.setBidAmount(amount);

        boolean success = bidService.placeBid(newBid);
        return success ? "SUCCESS: Bid placed successfully."
                       : "ERROR: Bid placement failed.";
    }

    // Get all bids for a specific auction
    public List<Bid> getBidsForAuction(String auctionId) {
        return bidService.getBidsForAuction(auctionId);
    }

    // Get all bids placed by a specific buyer
    public List<Bid> getBidsByBuyer(String buyerId) {
        return bidService.getBidsByBuyer(buyerId);
    }

    // Get highest bid for an auction
    public Optional<Bid> getHighestBid(String auctionId) {
        return bidService.getHighestBid(auctionId);
    }

    // Get all bids (admin view)
    public List<Bid> getAllBids() {
        return bidService.getBidsForAuction(null); // or implement getAllBids in service
    }

    // Delete a bid (admin cleanup)
    public String deleteBid(String bidId) {
        boolean deleted = bidService.deleteBid(bidId);
        return deleted ? "SUCCESS: Bid deleted."
                       : "ERROR: Bid not found.";
    }
}

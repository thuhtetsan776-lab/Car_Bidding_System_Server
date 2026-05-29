package controllers;

import models.Auction;
import models.Bid;
import services.AuctionService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class AuctionController {
    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    // Seller creates auction (status = PENDING)
    public String createAuction(String carId, String sellerId, double minBid,
                                LocalDateTime startTime, LocalDateTime endTime, int maxDuration) {
        Auction auction = new Auction();
        auction.setAuctionId(UUID.randomUUID().toString()); // ✅ generate unique ID
        auction.setCarId(carId);
        auction.setSellerId(sellerId);
        auction.setMinBid(minBid);
        auction.setStartTime(startTime);
        auction.setEndTime(endTime);
        auction.setStatus("PENDING");
        auction.setCreateAt(LocalDateTime.now()); // ✅ set create_at
        auction.setMaxDuration(maxDuration);

        boolean success = auctionService.createAuction(auction);
        return success ? "SUCCESS: Auction created and pending admin approval."
                       : "ERROR: Auction creation failed.";
    }

    // Admin approves auction (sets min bid and duration)
    public String approveAuction(String auctionId, double minBid, int durationMinutes) {
        Optional<Auction> auctionOpt = auctionService.getAuctionById(auctionId);
        if (auctionOpt.isEmpty()) {
            return "ERROR: Auction not found.";
        }
        Auction auction = auctionOpt.get();
        auction.setMinBid(minBid);
        auction.setStartTime(LocalDateTime.now());
        auction.setEndTime(LocalDateTime.now().plusMinutes(durationMinutes));
        auction.setStatus("ACTIVE");

        boolean success = auctionService.updateAuction(auction);
        return success ? "SUCCESS: Auction approved and activated."
                       : "ERROR: Auction approval failed.";
    }

    // Admin rejects auction
    public String rejectAuction(String auctionId) {
        return auctionService.rejectAuction(auctionId)
                ? "SUCCESS: Auction rejected."
                : "ERROR: Auction not found.";
    }

    // Automatically close auction and select winner
    public String closeAuction(String auctionId) {
        Optional<Auction> auctionOpt = auctionService.getAuctionById(auctionId);
        if (auctionOpt.isEmpty()) {
            return "ERROR: Auction not found.";
        }
        Auction auction = auctionOpt.get();
        if (!"ACTIVE".equals(auction.getStatus())) {
            return "ERROR: Auction is not active.";
        }

        Optional<Bid> highestOpt = auctionService.selectWinner(auctionId);
        if (highestOpt.isEmpty()) {
            auction.setStatus("CLOSED");
            auction.setWinnerId(null);
            auctionService.updateAuction(auction);
            return "SUCCESS: Auction closed with no bids.";
        }

        Bid highestBid = highestOpt.get();
        auction.setStatus("CLOSED");
        auction.setWinnerId(highestBid.getBuyerId());
        auctionService.updateAuction(auction);

        return "SUCCESS: Auction closed. Winner = " + highestBid.getBuyerId() +
               " with bid = " + highestBid.getBidAmount();
    }

    // Admin manually confirms winner (override)
    public String confirmWinner(String auctionId, String buyerId) {
        Optional<Auction> auctionOpt = auctionService.getAuctionById(auctionId);
        if (auctionOpt.isEmpty()) {
            return "ERROR: Auction not found.";
        }
        Auction auction = auctionOpt.get();
        auction.setStatus("CLOSED");
        auction.setWinnerId(buyerId);
        auctionService.updateAuction(auction);
        return "SUCCESS: Winner manually confirmed as " + buyerId;
    }

    // Get all auctions
    public String getAllAuctions() {
        List<Auction> auctions = auctionService.getAllAuctions();
        if (auctions.isEmpty()) {
            return "No auctions available.";
        }
        StringBuilder sb = new StringBuilder();
        for (Auction a : auctions) {
            sb.append(String.format("AuctionID=%s CarID=%s SellerID=%s MinBid=%.2f Status=%s\n",
                    a.getAuctionId(), a.getCarId(), a.getSellerId(), a.getMinBid(), a.getStatus()));
        }
        return sb.toString();
    }
    // 🔹 Get all auctions for a seller
    public String getSellerAuctions(String sellerId) {
        List<Auction> auctions = auctionService.getAuctionsBySeller(sellerId);
        if (auctions.isEmpty()) {
            return "No auctions found for seller " + sellerId;
        }
        // Format as CSV-like string for client
        return auctions.stream()
                .map(a -> a.getAuctionId() + "," +
                          a.getCarId() + "," +
                          a.getMinBid() + "," +
                          a.getStartTime() + "," +
                          a.getEndTime() + "," +
                          a.getStatus())
                .collect(Collectors.joining("\n"));
    }

    // 🔹 Delete auction by seller
    public String deleteAuction(String sellerId, String auctionId) {
        Optional<Auction> auctionOpt = auctionService.getAuctionById(auctionId);
        if (auctionOpt.isEmpty()) {
            return "ERROR: Auction not found.";
        }
        Auction auction = auctionOpt.get();
        if (!auction.getSellerId().equals(sellerId)) {
            return "ERROR: Seller not authorized to delete this auction.";
        }
        boolean success = auctionService.deleteAuction(auctionId);
        return success ? "SUCCESS: Auction deleted." : "ERROR: Auction deletion failed.";
    }
}

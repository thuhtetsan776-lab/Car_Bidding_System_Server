package controllers;

import models.AuctionRule;
import services.AuctionRuleService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RuleController {
    private final AuctionRuleService auctionRuleService;

    public RuleController(AuctionRuleService auctionRuleService) {
        this.auctionRuleService = auctionRuleService;
    }

    // Add a new auction rule
    public String addRule(String ruleName, String ruleValue) {
        AuctionRule rule = new AuctionRule();
        rule.setRuleName(ruleName);
        rule.setRuleValue(ruleValue);
        rule.setCreatedAt(LocalDateTime.now());

        boolean success = auctionRuleService.addRule(rule);
        return success ? "SUCCESS: Rule added (" + ruleName + " = " + ruleValue + ")"
                       : "ERROR: Failed to add rule.";
    }

    // Update an existing rule
    public String updateRule(String ruleId, String ruleValue) {
        Optional<AuctionRule> ruleOpt = auctionRuleService.getRuleById(ruleId);
        if (ruleOpt.isEmpty()) {
            return "ERROR: Rule not found.";
        }
        AuctionRule rule = ruleOpt.get();
        rule.setRuleValue(ruleValue);
        boolean success = auctionRuleService.updateRule(rule);
        return success ? "SUCCESS: Rule updated (" + rule.getRuleName() + " = " + ruleValue + ")"
                       : "ERROR: Failed to update rule.";
    }

    // Delete a rule
    public String deleteRule(String ruleId) {
        boolean deleted = auctionRuleService.deleteRule(ruleId);
        return deleted ? "SUCCESS: Rule deleted."
                       : "ERROR: Rule not found.";
    }

    // Get a specific rule by ID
    public Optional<AuctionRule> getRuleById(String ruleId) {
        return auctionRuleService.getRuleById(ruleId);
    }

    // Get all rules
    public List<AuctionRule> getAllRules() {
        return auctionRuleService.getAllRules();
    }

    // Get rule by name
    public Optional<AuctionRule> getRuleByName(String ruleName) {
        return auctionRuleService.getRuleByName(ruleName);
    }
}

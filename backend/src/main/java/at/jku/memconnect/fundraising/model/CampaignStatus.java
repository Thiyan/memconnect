package at.jku.memconnect.fundraising.model;

/** New requests are PENDING until an admin approves or rejects them ("Fundraising Approvals"). */
public enum CampaignStatus {
    PENDING,
    APPROVED,
    REJECTED
}

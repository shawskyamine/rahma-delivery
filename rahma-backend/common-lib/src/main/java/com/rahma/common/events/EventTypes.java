package com.rahma.common.events;

public final class EventTypes {
    public static final String USER_REGISTERED                 = "user.registered";
    public static final String ORGANIZATION_VERIFIED           = "organization.verified";
    public static final String DONATION_PUBLISHED              = "donation.published";
    public static final String DONATION_CANCELLED              = "donation.cancelled";
    public static final String DONATION_EXPIRED                = "donation.expired";
    public static final String CAMPAIGN_CONTRIBUTION_ADDED     = "campaign.contribution_added";
    public static final String BENEFICIARY_VERIFIED            = "beneficiary.verified";
    public static final String BENEFICIARY_REJECTED            = "beneficiary.rejected";
    public static final String AID_REQUEST_CREATED             = "aidrequest.created";
    public static final String AID_REQUEST_CANCELLED           = "aidrequest.cancelled";
    public static final String STOCK_LOW                       = "stock.low";
    public static final String STOCK_EXPIRING                  = "stock.expiring";
    public static final String MATCH_PROPOSED                  = "match.proposed";
    public static final String MATCH_APPROVED                  = "match.approved";
    public static final String MATCH_REJECTED                  = "match.rejected";
    public static final String DELIVERY_CREATED                = "delivery.created";
    public static final String DELIVERY_OFFERED                = "delivery.offered";
    public static final String DELIVERY_ASSIGNED               = "delivery.assigned";
    public static final String DELIVERY_PICKED_UP              = "delivery.picked_up";
    public static final String DELIVERY_STARTED                = "delivery.started";
    public static final String DELIVERY_COMPLETED              = "delivery.completed";
    public static final String DELIVERY_FAILED                 = "delivery.failed";
    public static final String PROOF_SUBMITTED                 = "proof.submitted";
    private EventTypes() {}
}
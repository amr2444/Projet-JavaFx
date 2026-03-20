package com.pfm.baccalaureat.model.services;

public class ValidationOutcome {
    private final boolean valid;
    private final boolean verifiedByApi; // vrai si l’API a confirmé
    private final String reason;         // message pour UI

    public ValidationOutcome(boolean valid, boolean verifiedByApi, String reason) {
        this.valid = valid;
        this.verifiedByApi = verifiedByApi;
        this.reason = reason;
    }

    public boolean isValid() { return valid; }
    public boolean isVerifiedByApi() { return verifiedByApi; }
    public String getReason() { return reason; }
}

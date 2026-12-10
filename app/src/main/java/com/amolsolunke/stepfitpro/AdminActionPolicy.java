package com.amolsolunke.stepfitpro;

/** Small, testable guards for administrator account and target identity checks. */
final class AdminActionPolicy {
    private AdminActionPolicy() {}

    static boolean isSameAccount(String expectedUid, String currentUid) {
        // Firebase UIDs are opaque identifiers: compare them exactly. Trimming
        // before comparison could make two distinct malformed values collide.
        return isPresent(expectedUid) && isPresent(currentUid)
                && expectedUid.equals(currentUid);
    }

    static boolean canManageTarget(String adminUid, String targetUid) {
        return isPresent(adminUid) && isPresent(targetUid)
                && !adminUid.equals(targetUid);
    }

    private static boolean isPresent(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

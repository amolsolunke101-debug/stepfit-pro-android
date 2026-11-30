package com.amolsolunke.stepfitpro;

/** Small, testable guards for administrator account and target identity checks. */
final class AdminActionPolicy {
    private AdminActionPolicy() {}

    static boolean isSameAccount(String expectedUid, String currentUid) {
        return isPresent(expectedUid) && isPresent(currentUid)
                && expectedUid.trim().equals(currentUid.trim());
    }

    static boolean canManageTarget(String adminUid, String targetUid) {
        return isPresent(adminUid) && isPresent(targetUid)
                && !adminUid.trim().equals(targetUid.trim());
    }

    private static boolean isPresent(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

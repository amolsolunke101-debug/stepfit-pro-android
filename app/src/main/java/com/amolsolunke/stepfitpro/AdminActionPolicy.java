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
        if (value == null || value.isEmpty()) {
            return false;
        }
        // String.trim() only handles a limited ASCII range. Reject Unicode
        // whitespace too, rather than accepting visually blank/malformed IDs.
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            if (Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint)) {
                return false;
            }
            offset += Character.charCount(codePoint);
        }
        return true;
    }
}

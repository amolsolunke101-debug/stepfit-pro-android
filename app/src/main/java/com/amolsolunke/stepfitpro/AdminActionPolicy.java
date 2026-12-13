package com.amolsolunke.stepfitpro;

/** Small, testable guards for administrator account and target identity checks. */
final class AdminActionPolicy {
    private AdminActionPolicy() {}

    static boolean isSameAccount(String expectedUid, String currentUid) {
        // Firebase UIDs are opaque identifiers: compare them exactly.
        return isPresent(expectedUid) && isPresent(currentUid)
                && expectedUid.equals(currentUid);
    }

    static boolean canManageTarget(String adminUid, String targetUid) {
        return isPresent(adminUid) && isPresent(targetUid)
                && !adminUid.equals(targetUid);
    }

    private static boolean isPresent(String value) {
        if (value == null || value.isEmpty()) return false;
        // Reject whitespace, control characters and invisible format characters
        // instead of normalizing opaque identifiers before security decisions.
        for (int offset = 0; offset < value.length();) {
            int cp = value.codePointAt(offset);
            int type = Character.getType(cp);
            if (Character.isWhitespace(cp) || Character.isSpaceChar(cp)
                    || Character.isISOControl(cp) || type == Character.FORMAT) {
                return false;
            }
            offset += Character.charCount(cp);
        }
        return true;
    }
}

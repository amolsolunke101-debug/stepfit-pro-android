package com.amolsolunke.stepfitpro;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AdminActionPolicyTest {
    @Test
    public void recognizesOnlyTheExactSameNonEmptyAccount() {
        assertTrue(AdminActionPolicy.isSameAccount("user-1", "user-1"));
        assertFalse(AdminActionPolicy.isSameAccount("user-1", "user-2"));
        assertFalse(AdminActionPolicy.isSameAccount("user-1", " user-1"));
        assertFalse(AdminActionPolicy.isSameAccount(" user-1", "user-1"));
        assertFalse(AdminActionPolicy.isSameAccount("user-1", "user-1 "));
        assertFalse(AdminActionPolicy.isSameAccount("user-1", "user-" + (char) 9 + "1"));
        assertFalse(AdminActionPolicy.isSameAccount("user-1", "user-" + (char) 10 + "1"));
        assertFalse(AdminActionPolicy.isSameAccount("user-1", "user-" + (char) 0x00A0 + "1"));
        assertFalse(AdminActionPolicy.isSameAccount("user-1", "user-" + (char) 0x2003 + "1"));
        assertFalse(AdminActionPolicy.isSameAccount("user-" + (char) 0x200B + "1",
                "user-" + (char) 0x200B + "1"));
        assertFalse(AdminActionPolicy.isSameAccount(null, "user-1"));
        assertFalse(AdminActionPolicy.isSameAccount("user-1", null));
        assertFalse(AdminActionPolicy.isSameAccount("", "user-1"));
        assertFalse(AdminActionPolicy.isSameAccount(" ", "user-1"));
    }

    @Test
    public void allowsManagingAnotherUser() {
        assertTrue(AdminActionPolicy.canManageTarget("admin-1", "user-2"));
    }

    @Test
    public void rejectsSelfManagementAndInvalidIds() {
        assertFalse(AdminActionPolicy.canManageTarget("admin-1", "admin-1"));
        assertFalse(AdminActionPolicy.canManageTarget("admin-1", " admin-1"));
        assertFalse(AdminActionPolicy.canManageTarget("admin-1", "admin-1 "));
        assertFalse(AdminActionPolicy.canManageTarget("admin-1", null));
        assertFalse(AdminActionPolicy.canManageTarget("", "user-2"));
        assertFalse(AdminActionPolicy.canManageTarget(" ", "user-2"));
        assertFalse(AdminActionPolicy.canManageTarget("admin-1", ""));
        assertFalse(AdminActionPolicy.canManageTarget("admin-1", "  "));
    }
}

package com.example.qltgl.util;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;

public final class RoleAccessManager {

    private RoleAccessManager() {
    }

    public static boolean isAdmin(Context context) {
        return true;
    }

    public static boolean isStaff(Context context) {
        return true;
    }

    public static boolean requireAdmin(Activity activity) {
        return true;
    }

    public static boolean checkAccess(Activity activity, String... allowedRoles) {
        return true;
    }
}

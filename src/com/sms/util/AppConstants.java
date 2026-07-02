package com.sms.util;

/**
 * Application-wide constants for FitFlow Pro.
 */
public final class AppConstants {

    private AppConstants() {}

    public static final String APP_NAME = "FitFlow Pro";
    public static final String APP_VERSION = "4.1.0";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_MEMBER = "MEMBER";

    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_EXPIRING = "Expiring Soon";
    public static final String STATUS_EXPIRED = "Expired";

    public static final int EXPIRING_SOON_DAYS = 7;

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_TOUCH = 44;

    public static final String PREFS_NODE = "com/sms/fitflow";
    public static final String PREFS_REMEMBER = "remember_me";
    public static final String PREFS_USERNAME = "saved_username";
    public static final String PREFS_ROLE = "saved_role";

    public static final String KEY_ADMIN_USERNAME = "admin_username";
    public static final String KEY_ADMIN_PASSWORD = "admin_password";
    public static final String KEY_GYM_NAME = "gym_name";
    public static final String KEY_CURRENCY = "currency";
    public static final String KEY_MEMBERS_CAN_EDIT_MEASUREMENTS = "members_can_edit_measurements";

    public static final String GOAL_WEIGHT_LOSS = "Weight Loss";
    public static final String GOAL_WEIGHT_GAIN = "Weight Gain";
    public static final String GOAL_MUSCLE_GAIN = "Muscle Gain";
    public static final String GOAL_MAINTENANCE = "Maintenance";
}

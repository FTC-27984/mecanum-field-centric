package org.firstinspires.ftc.teamcode.fieldcentric;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

/**
 * Settings for the field-centric mecanum drive. Change these to match your robot.
 *
 * Using the Panels dashboard? Add @Configurable (com.bylazar.configurables.annotations)
 * to this class to edit the doubles live without redeploying.
 */
public class FieldCentricConfig {

    // Hardware names. Must match the Driver Station robot configuration.
    public static String FRONT_LEFT_NAME = "frontLeft";
    public static String FRONT_RIGHT_NAME = "frontRight";
    public static String BACK_LEFT_NAME = "backLeft";
    public static String BACK_RIGHT_NAME = "backRight";
    public static String IMU_NAME = "imu";

    // Motor directions: 1 = as wired, -1 = reversed. Usually the right side is reversed
    // so positive power drives every wheel forward. Check by driving forward slowly: if a
    // wheel spins backward, flip its sign.
    public static int FRONT_LEFT_DIRECTION = 1;
    public static int BACK_LEFT_DIRECTION = 1;
    public static int FRONT_RIGHT_DIRECTION = -1;
    public static int BACK_RIGHT_DIRECTION = -1;

    // Scales every wheel's power. 1.0 = full speed.
    public static double DRIVE_SPEED_MULTIPLIER = 1.0;
    // Mecanum wheels strafe slower than they drive forward; this scales strafe up so
    // diagonal stick inputs (and field-centric driving) go the intended direction.
    public static double STRAFE_MULTIPLIER = 1.1;

    // Which way the Control Hub is mounted on the robot. The IMU needs this to report the
    // right heading; if it's wrong, field-centric driving goes the wrong way.
    public static RevHubOrientationOnRobot.LogoFacingDirection HUB_LOGO_FACING_DIRECTION =
            RevHubOrientationOnRobot.LogoFacingDirection.UP;
    public static RevHubOrientationOnRobot.UsbFacingDirection HUB_USB_FACING_DIRECTION =
            RevHubOrientationOnRobot.UsbFacingDirection.BACKWARD;
}

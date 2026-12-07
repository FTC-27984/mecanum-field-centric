package org.firstinspires.ftc.teamcode.fieldcentric;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import dev.nextftc.core.subsystems.Subsystem;
import dev.nextftc.ftc.ActiveOpMode;
import dev.nextftc.hardware.controllable.Controllable;
import dev.nextftc.hardware.impl.MotorEx;
import dev.nextftc.hardware.impl.VoltageCompensatingMotor;

/**
 * Standard 4-wheel mecanum drivetrain with the Control Hub's built-in IMU for heading.
 * Owns the hardware and wheel mixing only; reading the gamepad lives in
 * FieldCentricDriveCommand.
 *
 * Two NextFTC gotchas this class handles, because the subsystem is a singleton that
 * stays alive between OpModes:
 * - MotorEx.reverse() flips the current direction instead of setting it, so calling it
 *   in initialize() would flip the right side back on every other OpMode. Directions
 *   are set outright with setDirection() instead.
 * - MotorEx skips a power write within 0.01 of the last one it sent, and keeps that
 *   value between OpModes. initialize() writes 0 so the first command always goes out.
 */
public class MecanumDrivetrain implements Subsystem {

    public static final MecanumDrivetrain INSTANCE = new MecanumDrivetrain();

    private final MotorEx frontLeftMotor = new MotorEx(FieldCentricConfig.FRONT_LEFT_NAME);
    private final MotorEx frontRightMotor = new MotorEx(FieldCentricConfig.FRONT_RIGHT_NAME);
    private final MotorEx backLeftMotor = new MotorEx(FieldCentricConfig.BACK_LEFT_NAME);
    private final MotorEx backRightMotor = new MotorEx(FieldCentricConfig.BACK_RIGHT_NAME);

    // Wrapped so power is scaled up as the battery sags, keeping the feel consistent.
    private Controllable frontLeft;
    private Controllable frontRight;
    private Controllable backLeft;
    private Controllable backRight;

    private IMU imu;
    // Read once per loop in periodic() and cached; the IMU isn't covered by bulk reads.
    private double headingRadians = 0.0;

    private MecanumDrivetrain() {
    }

    @Override
    public void initialize() {
        frontLeftMotor.setDirection(FieldCentricConfig.FRONT_LEFT_DIRECTION);
        backLeftMotor.setDirection(FieldCentricConfig.BACK_LEFT_DIRECTION);
        frontRightMotor.setDirection(FieldCentricConfig.FRONT_RIGHT_DIRECTION);
        backRightMotor.setDirection(FieldCentricConfig.BACK_RIGHT_DIRECTION);

        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft = new VoltageCompensatingMotor(frontLeftMotor);
        frontRight = new VoltageCompensatingMotor(frontRightMotor);
        backLeft = new VoltageCompensatingMotor(backLeftMotor);
        backRight = new VoltageCompensatingMotor(backRightMotor);
        stop();

        imu = ActiveOpMode.hardwareMap().get(IMU.class, FieldCentricConfig.IMU_NAME);
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                FieldCentricConfig.HUB_LOGO_FACING_DIRECTION,
                FieldCentricConfig.HUB_USB_FACING_DIRECTION)));
    }

    @Override
    public void periodic() {
        headingRadians = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        ActiveOpMode.telemetry().addData("Heading (deg)", Math.toDegrees(headingRadians));
    }

    /** Robot heading in radians, counterclockwise positive, as of this loop's periodic(). */
    public double getHeadingRadians() {
        return headingRadians;
    }

    /** Makes the robot's current facing the new zero heading ("forward"). */
    public void resetYaw() {
        imu.resetYaw();
        headingRadians = 0.0;
    }

    /**
     * Mixes robot-relative inputs into wheel powers and writes them to the motors.
     *
     * @param forward -1.0 (backward) to 1.0 (forward)
     * @param strafe  -1.0 (left) to 1.0 (right)
     * @param turn    -1.0 (counterclockwise) to 1.0 (clockwise)
     */
    public void setDrivePowers(double forward, double strafe, double turn) {
        strafe *= FieldCentricConfig.STRAFE_MULTIPLIER;

        double fl = forward + strafe + turn;
        double fr = forward - strafe - turn;
        double bl = forward - strafe + turn;
        double br = forward + strafe - turn;

        // Scale all four down together if any is over 1, so the direction is kept.
        double max = Math.max(1.0, Math.max(Math.max(Math.abs(fl), Math.abs(fr)),
                Math.max(Math.abs(bl), Math.abs(br))));

        double speed = FieldCentricConfig.DRIVE_SPEED_MULTIPLIER;
        frontLeft.setPower((fl / max) * speed);
        frontRight.setPower((fr / max) * speed);
        backLeft.setPower((bl / max) * speed);
        backRight.setPower((br / max) * speed);
    }

    public void stop() {
        setDrivePowers(0.0, 0.0, 0.0);
    }
}

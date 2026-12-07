package org.firstinspires.ftc.teamcode.fieldcentric;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import dev.nextftc.core.commands.Command;
import dev.nextftc.ftc.ActiveOpMode;

/**
 * Drives the mecanum drivetrain from gamepad1, field-centric: pushing the stick forward
 * always moves the robot away from the driver, whichever way the robot is facing.
 *
 * - Left stick: drive and strafe. Right stick X: turn.
 * - A: make the robot's current facing the new "forward" (if driving feels crooked).
 * - Left bumper (hold): drive robot-centric instead, e.g. if the heading is off.
 *
 * Heading is zeroed when the command starts, so the robot should face away from the
 * driver at START. Schedule it once in onStartButtonPressed(); it never finishes.
 */
public class FieldCentricDriveCommand extends Command {

    private boolean lastResetYawButton = false;

    public FieldCentricDriveCommand() {
        requires(MecanumDrivetrain.INSTANCE);
        setInterruptible(true);
        named("Field-Centric Drive");
    }

    @Override
    public boolean isDone() {
        return false;
    }

    @Override
    public void start() {
        // The IMU keeps its yaw from power-up or a previous OpMode (e.g. auto), so without
        // this "forward" could point anywhere until the driver presses A.
        MecanumDrivetrain.INSTANCE.resetYaw();
    }

    @Override
    public void update() {
        boolean resetYawNow = ActiveOpMode.gamepad1().a;
        if (resetYawNow && !lastResetYawButton) {
            MecanumDrivetrain.INSTANCE.resetYaw();
        }
        lastResetYawButton = resetYawNow;

        double forward = -ActiveOpMode.gamepad1().left_stick_y; // stick up is negative
        double strafe = ActiveOpMode.gamepad1().left_stick_x;
        double turn = ActiveOpMode.gamepad1().right_stick_x;

        if (ActiveOpMode.gamepad1().left_bumper) {
            MecanumDrivetrain.INSTANCE.setDrivePowers(forward, strafe, turn);
            return;
        }

        // Rotate the stick vector by -heading so "forward" means "away from the driver".
        // Same approach as the FTC SDK's RobotTeleopMecanumFieldRelativeDrive sample.
        double theta = Math.atan2(forward, strafe);
        double r = Math.hypot(strafe, forward);
        theta = AngleUnit.normalizeRadians(theta - MecanumDrivetrain.INSTANCE.getHeadingRadians());

        double robotForward = r * Math.sin(theta);
        double robotStrafe = r * Math.cos(theta);

        MecanumDrivetrain.INSTANCE.setDrivePowers(robotForward, robotStrafe, turn);
    }

    @Override
    public void stop(boolean interrupted) {
        MecanumDrivetrain.INSTANCE.stop();
    }
}

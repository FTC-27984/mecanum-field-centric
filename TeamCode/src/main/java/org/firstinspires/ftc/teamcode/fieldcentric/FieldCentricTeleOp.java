package org.firstinspires.ftc.teamcode.fieldcentric;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import dev.nextftc.core.commands.CommandManager;
import dev.nextftc.core.components.SubsystemComponent;
import dev.nextftc.ftc.NextFTCOpMode;
import dev.nextftc.ftc.components.BulkReadComponent;

/** Example TeleOp: field-centric driving on gamepad1. Copy the pattern into your own TeleOp. */
@TeleOp(name = "Field-Centric Drive")
public class FieldCentricTeleOp extends NextFTCOpMode {

    public FieldCentricTeleOp() {
        addComponents(
                BulkReadComponent.INSTANCE,
                new SubsystemComponent(MecanumDrivetrain.INSTANCE)
        );
    }

    @Override
    public void onStartButtonPressed() {
        CommandManager.INSTANCE.scheduleCommand(new FieldCentricDriveCommand());
    }

    @Override
    public void onUpdate() {
        // Send this loop's telemetry once the subsystem has added its lines.
        telemetry.update();
    }
}

# mecanum-field-centric

Field-centric mecanum drivetrain code for FTC, built on [NextFTC](https://nextftc.dev). Pushing the stick forward always moves the robot away from the driver, whichever way the robot is facing.

Taken from team 27984's 2026-2027 robot (BIOBUZZ) so future seasons can reuse it.

## What's in it

All in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/fieldcentric/`:

| File | What it does |
|---|---|
| `FieldCentricConfig.java` | Hardware names, motor directions, speed, and Control Hub mounting. **Edit this for your robot.** |
| `MecanumDrivetrain.java` | Subsystem: the four motors, the IMU, and the wheel mixing |
| `FieldCentricDriveCommand.java` | Reads gamepad1 and drives field-centric |
| `FieldCentricTeleOp.java` | Example TeleOp that runs it |

## Using it

1. Copy the `fieldcentric` folder into your project at the same path.
2. Make sure `TeamCode` depends on NextFTC (tested with 1.0.1):
   ```gradle
   implementation 'dev.nextftc:ftc:1.0.1'
   implementation 'dev.nextftc:hardware:1.0.1'
   ```
3. In the Driver Station robot configuration, name the motors `frontLeft`, `frontRight`, `backLeft`, `backRight`, and the IMU `imu`. Or change the names in `FieldCentricConfig`.
4. Set `HUB_LOGO_FACING_DIRECTION` and `HUB_USB_FACING_DIRECTION` to how your Control Hub is mounted. If these are wrong, field-centric driving goes the wrong way.
5. Run **Field-Centric Drive**. Drive forward slowly. If any wheel spins backward, flip its `*_DIRECTION` in `FieldCentricConfig`.

To use it in your own TeleOp, add `MecanumDrivetrain.INSTANCE` to your `SubsystemComponent` and schedule `new FieldCentricDriveCommand()` in `onStartButtonPressed()`. See `FieldCentricTeleOp.java`.

## Controls (gamepad 1)

| Button | What it does |
|---|---|
| Left stick | Drive and strafe |
| Right stick (left/right) | Turn |
| A | Make the way the robot faces right now the new "forward" |
| Left bumper (hold) | Drive relative to the robot instead of the field |

Point the robot **away from the driver** before pressing START. That direction becomes "forward". If driving starts feeling crooked, point the robot away from you and press **A**.

## Things that bit us

- **Don't call `MotorEx.reverse()` in `initialize()`.** In NextFTC 1.0.1, `MotorEx.reverse()` flips the current direction. The subsystem is a singleton that lives between OpModes, so the right side ended up flipped on every other run (the robot drove fine once, then turned the next time). The code sets each direction outright with `setDirection()`.
- **`MotorEx` skips power writes within 0.01 of the last one**, and that cached value also lives between OpModes. If an OpMode stops with a motor running, the next OpMode's first command can be skipped. `initialize()` writes 0 to reset it.
- **Hub mounting matters.** The IMU reports heading relative to the hub, so the orientation settings have to match the robot or "forward" will be off.

## Tuning

- `DRIVE_SPEED_MULTIPLIER`: scales every wheel. Lower it for gentler driving.
- `STRAFE_MULTIPLIER`: mecanum strafes slower than it drives forward. Raise it (around 1.1) if diagonal driving curves toward forward.

Using the Panels dashboard? Add `@Configurable` to `FieldCentricConfig` to change these live.

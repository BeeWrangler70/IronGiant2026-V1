package org.firstinspires.ftc.teamcode.teamcode;

import static org.firstinspires.ftc.teamcode.teamcode.Launcher.LAUNCHER_STEP_UP_DOWN_VELOCITY;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

/**
 * Main TeleOp OpMode (Iterative OpMode) demonstrating driver control with GamepadController
 * and mechanism control with the Launcher and Intake subsystems.
 * <p>
 * Driver Controls (Gamepad 1):
 * <ul>
 *   <li>Left Stick: Drive Forward/Backward & Strafe Left/Right with exponential curve</li>
 *   <li>Right Stick: Turn/Yaw with deadzone filtering</li>
 *   <li>Left Bumper: Toggle Slow Drive Mode (50% speed)</li>
 *   <li>D-pad: Fine micro-stepping adjustments</li>
 * </ul>
 * Operator Controls (Gamepad 2):
 * <ul>
 *   <li>A Button: Toggle Launcher Flywheel ON / OFF</li>
 *   <li>B Button: Toggle Launcher Feeder Continuous ON / OFF</li>
 *   <li>X Button: Toggle Intake and Sweepers ON / OFF</li>
 *   <li>Y Button: Toggle Flower Picker between 0 and 160 (Starts at 160)</li>
 *   <li>Right Bumper: Spin Launcher Feeder a Quarter Turn Forward (~90°)</li>
 *   <li>Left Bumper: Spin Launcher Feeder a Quarter Turn Backwards (~90°)</li>
 *   <li>Left Trigger: Hold to Eject Ball (Drops launcher velocity to 600 and feeds 1 quarter turn)</li>
 * </ul>
 */
@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name = "Robot Centric")
public class TeleOp extends OpMode {

    // Drive Speed Modifiers
    protected static final double NORMAL_DRIVE_SPEED = 0.8;
    protected static final double SLOW_DRIVE_SPEED = 0.4;
    protected static final double TURN_SPEED = 0.6;
    protected static final double STICK_CURVE_EXPONENT = 2.0; // Quadratic response curve for precision

    // State Variables
    protected boolean launcherActive = false;

    // Robot Hardware Reference & Gamepad Controllers
    protected HardwareAndFunctions robot;
    protected GamepadController driver;
    protected GamepadController operator;
    protected Launcher launcher;

    @Override
    public void init() {
        // Instantiate robot helper passing this OpMode
        robot = new HardwareAndFunctions(this);

        // Wrap FTC gamepads into GamepadController instances
        driver = new GamepadController(gamepad1);
        operator = new GamepadController(gamepad2);

        // Initialize Robot Hardware (which initializes launcherSubsystem and intakeSubsystem)
        telemetry.addData("Status", "Initializing Hardware...");
        telemetry.update();
        robot.initialize(false);

        // Convenience reference to launcher subsystem
        launcher = robot.launcherSubsystem;

        telemetry.addData("Status", "Ready! Touch Play to start driving.");
        telemetry.update();
    }

    @Override
    public void init_loop() {
        // Optional loop while waiting for start after init
    }

    @Override
    public void start() {
        // Called once when START is pressed
        // Turn launcher on at the start of the game Logan 12-7-2026
        launcherActive = true;
        if (launcher != null) {
            launcher.setLauncherVelocity(Launcher.LAUNCHER_TARGET_VELOCITY);
        }
    }

    @Override
    public void loop() {
        // --- IMPORTANT: Update Gamepad Controllers at the start of each loop iteration ---
        driver.update();
        operator.update();

        // Update sensor readings and subsystem states
        robot.readSensors();
        launcher.update();

        // ==========================================
        // --- DRIVER CONTROLS (GAMEPAD 1) ---
        // ==========================================

        calculateAndExecuteDrive();

        // 3. Toggle Intake and Sweepers ON / OFF with 'X' Button single press
        if (driver.xOnce()) {
            robot.toggleIntake();
        }

        // 4. Reverse the intake while the right bumper is held down
        if (driver.isDown(GamepadController.Button.RIGHT_BUMPER)) {
            robot.reverseIntake();
        } else {
            if (robot.intakeSubsystem.isIntakeActive()) {
                robot.intakeSubsystem.setPower(robot.intakeSubsystem.getTargetPower());
            } else {
                robot.stopIntake();
            }
        }

        // ==========================================
        // --- OPERATOR CONTROLS (GAMEPAD 2) ---
        // ==========================================

        // 1. Toggle Launcher Flywheel ON / OFF with 'A' Button single press
        // 1. Toggle Launcher Flywheel ON / OFF with 'A' Button single press
        if (operator.aOnce()) {
            launcherActive = !launcherActive;
        }

        /**

        KEVIN CREATED THIS CODE FOR LOGAN

        THE IDEA

        The trigger buttons work differently.  They use values to define how much pressure is applied
        to the trigger instead of pressed and released.

        First we check if it was pressed, by checking for a number.  If there is a value it's true

        Then if it's true we know we want to eject a ball.

        We set the launcher to an eject speed then we eject the one ball.


        // --- Eject Control (Operator Left Trigger) ---
        boolean isEjecting = operator.getLeftTrigger() >= 0.25;

        // Apply target velocity first, then execute feed quarter turn if ejecting
        if (isEjecting) {
            launcher.setLauncherVelocity(Launcher.EJECT_VELOCITY);
            if (operator.leftTriggerOnce()) {
                robot.feedQuarterTurn();
            }
        } else if (launcherActive) {
            launcher.setLauncherVelocity(launcher.launcherTargetVelocity);
        } else {
            launcher.stopLauncher();
        }
        */

        // 2. Toggle Launcher Feeder Continuous ON / OFF with 'B' Button single press
        /*
        TURNING THIS FUNCTION OFF FOR NOW UNTIL WE GET DONE WITH SCRIMMAGE
        WE WILL COME BACK AND TRY TO FIX THIS IN OUR lAUNCHER TESTOP PROGRAM
         */
//        if (operator.bOnce()) {
//            launcher.toggleFeeder();
//        }

        // 4. Spin launcher feeder a quarter turn forward with Right Bumper single press
        if (operator.rightBumperOnce()) {
            robot.feedQuarterTurn();
        }

        // 5. Spin launcher feeder a quarter turn backwards with Left Bumper single press
        if (operator.leftBumperOnce()) {
            robot.feedQuarterTurnBackwards();
        }

        // 6. Toggle Flower Picker between 0 and 160 with Y Button single press
        if (operator.yOnce()) {
            robot.toggleFlowerPicker();
        }

        // 5. Adjust Launcher Target Velocity with D-Pad Up / Down (by +/- speed step)
        if (operator.dpadUpOnce()) {
            launcher.launcherTargetVelocity += LAUNCHER_STEP_UP_DOWN_VELOCITY;
        } else if (operator.dpadDownOnce()) {
            launcher.launcherTargetVelocity = Math.max(0, launcher.launcherTargetVelocity - LAUNCHER_STEP_UP_DOWN_VELOCITY);
        }

        // ==========================================
        // --- TELEMETRY / DIAGNOSTICS ---
        // ==========================================
        robot.sendTelemetry();
    }

    /**
     * Calculates drive, strafe, and yaw powers and commands the robot.
     * Can be overridden by subclasses (e.g. TelopFieldCentric).
     */
    protected void calculateAndExecuteDrive() {
        // 1. Read Joystick Inputs with Exponential Response Curve & Deadzone
        double drive  = -driver.getLeftStickYCurve(STICK_CURVE_EXPONENT);
        double strafe = -driver.getLeftStickXCurve(STICK_CURVE_EXPONENT);
        double yaw    = -driver.getRightStickXCurve(STICK_CURVE_EXPONENT) * TURN_SPEED;

        // 2. Precise Micro-Stepping using D-Pad (overrides joystick input when pressed)
        if (driver.isDown(GamepadController.Button.DPAD_UP)) {
            drive = SLOW_DRIVE_SPEED / 2.0;
        } else if (driver.isDown(GamepadController.Button.DPAD_DOWN)) {
            drive = -SLOW_DRIVE_SPEED / 2.0;
        } else if (driver.isDown(GamepadController.Button.DPAD_LEFT)) {
            strafe = SLOW_DRIVE_SPEED / 2.0;
        } else if (driver.isDown(GamepadController.Button.DPAD_RIGHT)) {
            strafe = -SLOW_DRIVE_SPEED / 2.0;
        }

        // Send movement command to hardware
        robot.moveRobot(drive, strafe, yaw);
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stopRobot();
            if (launcher != null) {
                launcher.stopLauncher();
            }
        }
    }
}

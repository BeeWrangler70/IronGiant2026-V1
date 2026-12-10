package org.firstinspires.ftc.teamcode.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Abstract Base Class for all Autonomous OpModes.
 * <p>
 * Handles common hardware initialization, subsystem reference setup,
 * timer instantiation, IMU recalibration, and stop cleanup.
 */
public abstract class BaseAutoOpMode extends OpMode {

    protected HardwareAndFunctions robot;
    protected Launcher launcher;
    protected final ElapsedTime stateTimer = new ElapsedTime();
    protected final ElapsedTime holdTimer = new ElapsedTime();

    @Override
    public void init() {
        robot = new HardwareAndFunctions(this);
        telemetry.addData("Status", "Initializing Iterative Autonomous...");
        telemetry.update();

        robot.initialize(true);
        launcher = robot.launcherSubsystem;

        robot.imu.resetYaw();
        robot.odo.recalibrateIMU();  // Only call this for Autonomous one time

        telemetry.addData("Status", "Ready! Waiting for Start.");
        telemetry.update();
    }

    @Override
    public void start() {
        stateTimer.reset();
        holdTimer.reset();
        if (robot != null && robot.flowerPickerSubsystem != null) {
            robot.setFlowerPickerTo0();
        }
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stopIntake();
            robot.stopLauncher();
            robot.stopRobot();
        }
    }
}

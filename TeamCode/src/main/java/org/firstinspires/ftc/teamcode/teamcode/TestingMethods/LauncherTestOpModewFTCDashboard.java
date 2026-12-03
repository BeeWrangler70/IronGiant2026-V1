package org.firstinspires.ftc.teamcode.teamcode.TestingMethods;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.teamcode.GamepadController;

/**
 * Standalone OpMode (Iterative OpMode) for testing the launcher motor with gamepad controls
 * and FTC Dashboard integration.
 */
@Config
@Disabled
@TeleOp(name = "Launcher Test OpMode - Dash", group = "Test")
public class LauncherTestOpModewFTCDashboard extends OpMode {

    private static final double VELOCITY_STEP = 10.0;
    private static final double MIN_VELOCITY = 0.0;
    private static final double MAX_VELOCITY = 2000.0;

    // FTC Dashboard configurable static variable
    public static double targetVelocity = 1180.0;
    public static double P = 15.0;
    public static double I = 0.0;
    public static double D = 0.0;
    public static double F = 13.6;

    private DcMotorEx launcher;
    private boolean launcherRunning = false;
    private GamepadController driver;
    private FtcDashboard dashboard;

    @Override
    public void init() {
        driver = new GamepadController(gamepad1);
        dashboard = FtcDashboard.getInstance();

        telemetry.addData("Status", "Initializing Launcher Test (Dashboard)...");
        telemetry.update();

        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        launcher.setDirection(DcMotor.Direction.FORWARD);
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(P, I, D, F));

        telemetry.addData("Status", "Ready! Press Play.");
        telemetry.addLine("=== Controls ===");
        telemetry.addData("A / B Button", "Start / Stop Launcher");
        telemetry.addData("D-Pad Up/Down", "Adjust Target Velocity (±10)");
        telemetry.addLine("=== FTC Dashboard ===");
        telemetry.addData("1. Wi-Fi", "Connect to RC Wi-Fi network");
        telemetry.addData("2. Browser", "Open http://192.168.43.1:8080/dash");
        telemetry.update();
    }

    @Override
    public void loop() {
        driver.update();

        // 1. Start / Stop controls
        if (driver.aOnce()) {
            launcherRunning = true;
        } else if (driver.bOnce()) {
            launcherRunning = false;
        }

        // 2. Adjust target velocity on the fly using D-pad Up and D-pad Down
        if (driver.dpadUpOnce()) {
            targetVelocity = Math.min(targetVelocity + VELOCITY_STEP, MAX_VELOCITY);
        } else if (driver.dpadDownOnce()) {
            targetVelocity = Math.max(targetVelocity - VELOCITY_STEP, MIN_VELOCITY);
        }

        // Dynamically update PIDF coefficients if tuned in FTC Dashboard
        PIDFCoefficients currentPidf = launcher.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
        if (currentPidf.p != P || currentPidf.i != I || currentPidf.d != D || currentPidf.f != F) {
            launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(P, I, D, F));
        }

        // 3. Apply power/velocity to motor
        if (launcherRunning) {
            launcher.setVelocity(targetVelocity);
        } else {
            launcher.setPower(0.0);
        }

        // 4. Telemetry reporting (Driver Station & FTC Dashboard)
        telemetry.addData("Launcher State", launcherRunning ? "RUNNING" : "STOPPED");
        telemetry.addData("Target Velocity", "%.1f Ticks/Sec", targetVelocity);
        telemetry.addData("Current Velocity", "%.1f Ticks/Sec", launcher.getVelocity());
        telemetry.addData("Motor Power", "%.2f", launcher.getPower());
        telemetry.addData("P", P);
        telemetry.addData("I", I);
        telemetry.addData("D", D);
        telemetry.addData("F", F);
        telemetry.update();

        // FTC Dashboard telemetry packet
        TelemetryPacket packet = new TelemetryPacket();
        packet.put("Launcher Running", launcherRunning);
        packet.put("Target Velocity", targetVelocity);
        packet.put("Current Velocity", launcher.getVelocity());
        packet.put("Motor Power", launcher.getPower());
        packet.put("P", P);
        packet.put("I", I);
        packet.put("D", D);
        packet.put("F", F);
        dashboard.sendTelemetryPacket(packet);
    }

    @Override
    public void stop() {
        if (launcher != null) {
            launcher.setPower(0.0);
        }
    }
}

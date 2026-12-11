package org.firstinspires.ftc.teamcode.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Subsystem class responsible for managing the Flower Picker servo mechanism.
 * Toggles between pickerDownAngle (default 30°) and pickerUpAngle (default 138°).
 * Starts at the down position (30°) when initialized/started.
 */
@Config
public class FlowerPicker {

    // Configurable via FTC Dashboard (0 to 180 degrees)
    public static double pickerUpAngle = 136.0;
    public static double pickerDownAngle = 30.0;

    public Servo pickerServo;

    private boolean isUp = false;

    /**
     * Initializes the flower picker servo using the hardware map.
     *
     * @param hardwareMap FTC OpMode hardwareMap instance.
     */
    public void init(HardwareMap hardwareMap) {
        pickerServo = hardwareMap.get(Servo.class, "flower_picker");
        pickerServo.setDirection(Servo.Direction.FORWARD);
    }

    /**
     * Moves the servo to the down position (default 30°).
     */
    public void toDown() {
        if (pickerServo != null) {
            double position = pickerDownAngle / 180.0;
            pickerServo.setPosition(Math.max(0.0, Math.min(1.0, position)));
        }
        isUp = false;
    }

    /**
     * Compatibility alias for toDown() / moving to 0.
     */
    public void to0() {
        toDown();
    }

    /**
     * Moves the servo to the configured up position (default 138°).
     */
    public void toUp() {
        if (pickerServo != null) {
            double position = pickerUpAngle / 180.0;
            pickerServo.setPosition(Math.max(0.0, Math.min(1.0, position)));
        }
        isUp = true;
    }

    /**
     * Compatibility alias for toUp().
     */
    public void to160() {
        toUp();
    }

    /**
     * Toggles the picker servo position between the down position (30°) and the up position (138°).
     */
    public void toggle() {
        if (isUp) {
            toDown();
        } else {
            toUp();
        }
    }

    /**
     * Returns whether the flower picker is currently at the up position.
     */
    public boolean isUp() {
        return isUp;
    }

    /**
     * Compatibility alias for isUp().
     */
    public boolean isAt160() {
        return isUp;
    }

    /**
     * Gets the current servo position converted to approximate degrees (0° - 180°).
     */
    public double getCurrentAngle() {
        return pickerServo != null ? pickerServo.getPosition() * 180.0 : 0.0;
    }

    /**
     * Returns a human-readable status string for telemetry (e.g. "UP (138.0°)" or "DOWN (30.0°)").
     */
    public String getStatusString() {
        if (pickerServo == null) return "NOT INITIALIZED";
        return String.format("%s (%.1f°)", isUp ? "UP" : "DOWN", getCurrentAngle());
    }
}

package org.firstinspires.ftc.teamcode.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;

/**
 * Subsystem class responsible for managing the Flower Picker servo mechanism.
 * Toggles between pickerDownAngle (default 30°, servo turned OFF) and pickerUpAngle (default 138°, servo turned ON).
 * Starts at the down position (30°) with servo turned OFF when initialized/started.
 */
@Config
public class FlowerPicker {

    // Configurable via FTC Dashboard (0 to 180 degrees)
    public static double pickerUpAngle = 138.0;
    public static double pickerDownAngle = 30.0;

    public ServoImplEx pickerServo;

    private boolean isUp = false;

    /**
     * Initializes the flower picker servo using the hardware map.
     * Sets initial position to target down position (30°) and disables PWM (turns servo OFF).
     *
     * @param hardwareMap FTC OpMode hardwareMap instance.
     */
    public void init(HardwareMap hardwareMap) {
        pickerServo = hardwareMap.get(ServoImplEx.class, "flower_picker");
        pickerServo.setDirection(ServoImplEx.Direction.FORWARD);
        toDown();
    }

    /**
     * Moves the servo to the down position (default 30°) and turns off the servo (disables PWM).
     */
    public void toDown() {
        if (pickerServo != null) {
            double position = pickerDownAngle / 180.0;
            pickerServo.setPosition(Math.max(0.0, Math.min(1.0, position)));
            pickerServo.setPwmDisable();  //disable the servo to make sure it doesn't get damaged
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
     * Enables PWM (turns servo ON) and moves the servo to the configured up position (default 138°).
     */
    public void toUp() {
        if (pickerServo != null) {
            pickerServo.setPwmEnable();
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
     * Toggles the picker servo position between the down position (OFF) and the up position (ON).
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
}

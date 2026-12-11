package org.firstinspires.ftc.teamcode.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Autonomous OpMode (Iterative OpMode) using a non-blocking state machine
 * and HardwareAndFunctions / Proportional Controllers for precise movement.
 * <p>
 * Sequence:
 * <ul>
 *   <li>Turn on launcher flywheel (wait 1.5 sec)</li>
 *   <li>Shoot 4 balls using feedQuarterTurn with 0.5 second waits between each shot</li>
 *   <li>Stop launcher</li>
 *   <li>Drive and strafe movements</li>
 * </ul>
 */
@Autonomous(name = "Autonomous 4", group = "Autonomous", preselectTeleOp = "Robot Centric")
public class Autonomous4OpMode extends BaseAutoOpMode {

    private int ballsShot = 0;

    private final double WAIT_FOR_SPIN_UP_TIME = 2;
    private final int BALLS_TO_SHOOT = 6;

    private final double WAIT_BETWEEN_SHOTS_TIME = 1;

    private enum AutoState {
        SPIN_UP_LAUNCHER,
        WAIT_FOR_SPIN_UP,
        START_FEEDER,
        SHOOT_BALL,
        WAIT_BETWEEN_SHOTS,
        STOP_LAUNCHER,
        FLOWER,
        DONE,
        PARK,
        SHOOT_BALL2,
        WAIT_BETWEEN_SHOTS2,
        STOP_LAUNCHER2
    }
    private AutoState currentState = AutoState.SPIN_UP_LAUNCHER;

    @Override
    public void start() {
        super.start();
        ballsShot = 0;
        currentState = AutoState.SPIN_UP_LAUNCHER;
    }

    @Override
    public void loop() {
        // 1. Always update sensors and subsystem states
        robot.readSensors();
        launcher.update();

        switch (currentState) {
            case SPIN_UP_LAUNCHER:
                robot.setLauncherVelocity(Launcher.LAUNCHER_TARGET_VELOCITY);
                stateTimer.reset();
                currentState = AutoState.WAIT_FOR_SPIN_UP;
                break;

            case WAIT_FOR_SPIN_UP:
                if (stateTimer.seconds() >= WAIT_FOR_SPIN_UP_TIME) {
                    currentState = AutoState.START_FEEDER;
                }
                break;

            case START_FEEDER:
                ballsShot = 0;
                currentState = AutoState.SHOOT_BALL;
                break;

            case SHOOT_BALL:
                if (ballsShot < BALLS_TO_SHOOT) {
                    robot.feedQuarterTurn();
                    ballsShot++;
                    stateTimer.reset();
                    currentState = AutoState.WAIT_BETWEEN_SHOTS;
                } else {
                    currentState = AutoState.STOP_LAUNCHER;
                }
                break;

            case WAIT_BETWEEN_SHOTS:
                if (stateTimer.seconds() >= WAIT_BETWEEN_SHOTS_TIME) {
                    currentState = AutoState.SHOOT_BALL;
                }
                break;

            case STOP_LAUNCHER:

                robot.stopFeeder();
                robot.stopLauncher();
                currentState = AutoState.FLOWER;
                break;

            case FLOWER:
                robot.strafe( -24, 0.60,0.15);      // Strafe in the direction of our colors flower
                robot.turnTo( 17, 0.50, 0.15);
                robot.drive(-30, 0.50, 0.15);
                robot.turnTo(-90, 0.50, 0.15);
                robot.drive(-2,0.50,0.15);
                robot.toggleIntake();

                robot.toggleFlowerPicker();
                if (stateTimer.seconds() >= 2);
                robot.drive(18,0.4,0.15);
                robot.turnTo(5,0.40,0.15);
                if (stateTimer.seconds() >= 1);
                robot.drive(-1.5,0.4,0.15);
                robot.drive(1.5,0.4,0.15 );
                robot.drive(-1.5,0.4,0.15);
                robot.toggleFlowerPicker();
                robot.toggleIntake();
                //robot.turnTo(90, 0.50, 0.15);
                //robot.drive(-30,0.6,0.15);
                //robot.turnTo(-17, 0.50, 0.15);
                //robot.strafe( 24, 0.60,0.15);//
                //currentState = AutoState.SHOOT_BALL2;
                //break;

           // case SHOOT_BALL2:
            //   if (ballsShot < BALLS_TO_SHOOT) {
              //      robot.feedQuarterTurn();
                //    ballsShot++;
                  //  stateTimer.reset();
                    //currentState = AutoState.WAIT_BETWEEN_SHOTS2;
                //} else {
                  //  currentState = AutoState.STOP_LAUNCHER2;
                //}
                //break;

            //case WAIT_BETWEEN_SHOTS2:
              //  if (stateTimer.seconds() >= WAIT_BETWEEN_SHOTS_TIME) {
                //    currentState = AutoState.SHOOT_BALL;
               // }
                //break;

            //case STOP_LAUNCHER2:
              //  robot.stopFeeder();
                //robot.stopLauncher();
                //currentState = AutoState.PARK;
                //break;

            case PARK:
                currentState = AutoState.DONE;
                break;

            case DONE:
                robot.stopIntake();
                robot.stopLauncher();
                robot.stopRobot();
                break;
        }

        // Telemetry status update
        robot.sendTelemetry(currentState, ballsShot);
    }
}

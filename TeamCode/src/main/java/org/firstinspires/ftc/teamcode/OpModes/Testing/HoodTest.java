package org.firstinspires.ftc.teamcode.OpModes.Testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Global.RobotConfig;
import org.firstinspires.ftc.teamcode.Util.Algebra;

@Utility(name = "Hood Test")
public class HoodTest extends LinearOpMode {

    @Override
    public void runOpMode() {
        Servo hood = hardwareMap.get(Servo.class, RobotConfig.Hardware.HOOD_SERVO);
        hood.setDirection(Servo.Direction.FORWARD);

        double position = 0.0;
        double step = 0.01;
        hood.setPosition(position);

        telemetry.addLine("Hood Test");
        telemetry.addData("Position", "%.3f", position);
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.dpad_up) {
                position += step;
            }
            if (gamepad1.dpad_down) {
                position -= step;
            }

            position = Algebra.clamp(0.0, 1.0, position);
            hood.setPosition(position);

            telemetry.addData("Hood Position", "%.3f", position);
            telemetry.addData("Adjustment Step", "%.3f", step);
            telemetry.addLine("D-pad Up: Increase");
            telemetry.addLine("D-pad Down: Decrease");
            telemetry.update();

            sleep(100);
        }
    }
}
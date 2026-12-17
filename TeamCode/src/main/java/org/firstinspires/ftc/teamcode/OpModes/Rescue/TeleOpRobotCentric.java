package org.firstinspires.ftc.teamcode.OpModes.Rescue;


import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.Global.RobotConfig;

@TeleOp(name = "TeleOp Robot Centric", group = "Rescue")
public class TeleOpRobotCentric extends LinearOpMode {
    private static final double DEADZONE = 0.04;

    @Override
    public void runOpMode() {

        DcMotor frontLeft = hardwareMap.get(DcMotor.class, RobotConfig.Hardware.FRONT_LEFT);
        DcMotor backLeft = hardwareMap.get(DcMotor.class, RobotConfig.Hardware.BACK_LEFT);
        DcMotor frontRight = hardwareMap.get(DcMotor.class, RobotConfig.Hardware.FRONT_RIGHT);
        DcMotor backRight = hardwareMap.get(DcMotor.class, RobotConfig.Hardware.BACK_RIGHT);

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();

        while (opModeIsActive()) {
            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double rotation = gamepad1.right_stick_x;

            // Basic deadzone
            if (Math.abs(y) < DEADZONE) y = 0;
            if (Math.abs(x) < DEADZONE) x = 0;
            if (Math.abs(rotation) < DEADZONE) rotation = 0;

            // Mecanum drive
            double fl = y + x + rotation;
            double bl = y - x + rotation;
            double fr = y - x - rotation;
            double br = y + x - rotation;

            // Normalize
            double max = Math.max(1.0, Math.max(
                    Math.max(Math.abs(fl), Math.abs(bl)),
                    Math.max(Math.abs(fr), Math.abs(br))
            ));

            frontLeft.setPower(fl / max);
            backLeft.setPower(bl / max);
            frontRight.setPower(fr / max);
            backRight.setPower(br / max);
        }

        frontLeft.setPower(0);
        backLeft.setPower(0);
        frontRight.setPower(0);
        backRight.setPower(0);
    }

}

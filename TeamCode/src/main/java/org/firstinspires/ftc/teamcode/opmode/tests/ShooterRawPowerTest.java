package org.firstinspires.ftc.teamcode.opmode.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Utility
public class ShooterRawPowerTest extends LinearOpMode {

    @Override
    public void runOpMode() {
        DcMotorEx ls, rs;
        ls = hardwareMap.get(DcMotorEx.class, "shooterL");
        rs = hardwareMap.get(DcMotorEx.class, "shooterR");
        rs.setDirection(DcMotorSimple.Direction.REVERSE);
        waitForStart();

        while (opModeIsActive()) {
            ls.setPower(gamepad1.left_stick_y);
            rs.setPower(gamepad1.left_stick_y);

            telemetry.addData("RPM", -ls.getVelocity());
            telemetry.update();
        }
    }
}

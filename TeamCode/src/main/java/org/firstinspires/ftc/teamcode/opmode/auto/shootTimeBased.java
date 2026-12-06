package org.firstinspires.ftc.teamcode.opmode.auto;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.ImuOrientationOnRobot;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@Config
@Autonomous
public class shootTimeBased extends LinearOpMode {
    public static double driveToShootTime = 1.125;
    public static double shootTime = 3;
    public static double turnToDegree = 90;
    DcMotor bl,br,fl,fr;
    IMU imu;

    Shooter s;
    Intake i;

    ElapsedTime waitTime = new ElapsedTime();
    String state = "N/A";

    @Override
    public void runOpMode() {
        bl = hardwareMap.get(DcMotor.class,"bl");
        br = hardwareMap.get(DcMotor.class,"br");
        fl = hardwareMap.get(DcMotor.class,"fl");
        fr = hardwareMap.get(DcMotor.class,"fr");
        br.setDirection(DcMotorSimple.Direction.REVERSE);
        fr.setDirection(DcMotorSimple.Direction.REVERSE);

        br.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        imu = hardwareMap.get(IMU.class, "imu");
        imu.initialize((
                new IMU.Parameters(new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                        RevHubOrientationOnRobot.UsbFacingDirection.DOWN
                        ))
        ));

        s = new Shooter(hardwareMap);
        i = new Intake(hardwareMap);

        imu.resetYaw();

        while (opModeInInit()) {
            if (gamepad1.dpadUpWasPressed()) driveToShootTime += 0.5;
            if (gamepad1.dpadDownWasPressed()) driveToShootTime -= 0.5;

            if (gamepad1.dpadRightWasPressed()) shootTime += 0.25;
            if (gamepad1.dpadLeftWasPressed()) shootTime -= 0.25;

            telemetry.addLine("Dpad Up/Down to change drive time");
            telemetry.addData("Shoot Time", shootTime +" second(s)");
            telemetry.addData("Drive To Shoot Time", driveToShootTime +" second(s)");
            telemetry.addData("Target Degrees", turnToDegree +" degrees");
            telemetry.addData("yaw",imu.getRobotYawPitchRollAngles().getYaw());
            telemetry.update();
        }

        s.closeHood();

        waitForStart();
        s.close();

        state = "Initial Drive";
        driveForTime(0.3,0,0,driveToShootTime);
        while (!s.atTarget()) periodic();
        i.spinInSlow();
        s.pollen();
        state = "Shooting";
        waits(shootTime);
        s.closeHood();
        i.spinIdle();
        turnToDegree(0.15,0,1);
        state = "Drive to Park 1";
        driveForTime(0.4,0,0,2.25);
        turnToDegree(0.15,0,1);
        driveForTime(0.4,0,0,2.5);
        state = "Turn to Park";
        turnToDegree(0.2,turnToDegree,1.5);
        state = "Drive to Park 2";
        driveForTime(0.5,0,0,3.5);
        state = "Back Off Wall";
        driveForTime(-0.25,0,0,0.25);
    }
    private void periodic() {
        s.periodic();
        telemetry.addData("Shooter RPM", s.getVelocity());
        telemetry.addData("Shooter Target", s.getTarget());
        telemetry.addData("State",state);
        telemetry.addData("Function Time", waitTime.seconds());
        telemetry.update();
    }
    private void drive(double x,double y,double pivot) {
        bl.setPower(-x - pivot + y);
        br.setPower(-x + pivot - y);
        fr.setPower(-x + pivot + y);
        fl.setPower(-x - pivot - y);
    }
    private void turnToDegree(double speed, double degree, double error) {
        speed *= -Math.signum(angleDifference(imu.getRobotYawPitchRollAngles().getYaw(), degree));
        drive(0,0,speed);
        while (Math.abs(imu.getRobotYawPitchRollAngles().getYaw() - degree) > error && opModeIsActive()) periodic();
        drive(0,0,0);
    }
    private double angleDifference ( double current, double target) {
        return ((target - current + 540) % 360) - 180;
    }
    private void driveForTime(double x, double y, double pivot, double seconds) {
        drive(x,y,pivot);
        waits(seconds);
        drive(0,0,0);
    }
    private void waits(double seconds) {
        waitTime.reset();
        while (waitTime.seconds() < seconds && opModeIsActive()) periodic();
    }
}

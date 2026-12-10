package org.firstinspires.ftc.teamcode.opmode.autoOld;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.localization.Localizer;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@Config
@Disabled
@Autonomous
public class shootAutoBasic extends LinearOpMode {
    public static double driveError = 1.5;
    public static double shootTime = 3;
    public static double turnToDegree = 90;
    DcMotor bl,br,fl,fr;
    IMU imu;
    Localizer l;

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

        l = new PinpointLocalizer(hardwareMap, Constants.localizerConfig);

        s = new Shooter(hardwareMap);
        i = new Intake(hardwareMap);

        imu.resetYaw();
        l.reset();
        l.setPose(new Pose(0,0,0));
        Pose pose;
        while (opModeInInit()) {
            if (gamepad1.dpadUpWasPressed()) driveError += 0.25;
            if (gamepad1.dpadDownWasPressed()) driveError -= 0.25;

            if (gamepad1.dpadRightWasPressed()) shootTime += 0.25;
            if (gamepad1.dpadLeftWasPressed()) shootTime -= 0.25;

            l.update();
            pose = l.pose();
            telemetry.addLine("Dpad Up/Down to change drive time");
            telemetry.addData("Shoot Time", shootTime +" second(s)");
            telemetry.addData("Drive To Shoot Time", driveError +" second(s)");
            telemetry.addData("Target Degrees", turnToDegree +" degrees");
            telemetry.addData("yaw",imu.getRobotYawPitchRollAngles().getYaw());
//            telemetry.addData("pos", l.pose());
            telemetry.addLine(String.format("Pos: X: %.2f, Y: %.2f, Yaw: %.2f", pose.x(),pose.y(),pose.heading()));
            telemetry.update();
        }

        s.closeHood();

        waitForStart();
        s.close();

        state = "Initial Drive";
        driveForwardX(0.3,18,driveError);
        while (!s.atTarget()) periodic();
        i.spinInSlow();
        s.pollen();
        state = "Shooting";
        waits(shootTime);
        s.closeHood();
        i.spinIdle();
        turnToDegree(0.15,0,1);
        state = "Drive to Park 1";
        driveForwardX(0.4,48,driveError);
        turnToDegree(0.15,0,1);
        driveForwardX(0.4,108,driveError);
        state = "Turn to Park";
        turnToDegree(0.2,turnToDegree,1.5);
        state = "Drive to Park 2";
        driveForTime(0.5,0,0,3.5);
        state = "Back Off Wall";
        driveForTime(-0.25,0,0,0.25);
    }
    private void periodic() {
        s.periodic();
        l.update();
        telemetry.addData("Shooter RPM", s.getVelocity());
        telemetry.addData("Shooter Target", s.getTarget());
        telemetry.addData("pos", l.pose());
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
    private void driveForwardX(double speed, double inches, double error) {
        drive(speed,0,0);
        while (Math.abs(l.pose().x() - inches) > error) {
            periodic();
        }
        drive(0,0,0);
    }
    private void driveForwardY(double speed, double inches, double error) {
        drive(speed,0,0);
        while (Math.abs(l.pose().y() - inches) < error) {
            periodic();
        }
        drive(0,0,0);
    }
    private void waits(double seconds) {
        waitTime.reset();
        while (waitTime.seconds() < seconds && opModeIsActive()) periodic();
    }
}

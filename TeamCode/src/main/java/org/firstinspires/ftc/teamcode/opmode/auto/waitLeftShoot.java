package org.firstinspires.ftc.teamcode.opmode.auto;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;
import static org.firstinspires.ftc.teamcode.config.FieldPoses.redIntakeGarden;
import static org.firstinspires.ftc.teamcode.config.FieldPoses.redParkControl;
import static org.firstinspires.ftc.teamcode.config.FieldPoses.redParkLeft;
import static org.firstinspires.ftc.teamcode.config.FieldPoses.redParkRight;
import static org.firstinspires.ftc.teamcode.config.FieldPoses.redPreGarden;
import static org.firstinspires.ftc.teamcode.config.FieldPoses.redShootControl;
import static org.firstinspires.ftc.teamcode.config.FieldPoses.redShootLeft;
import static org.firstinspires.ftc.teamcode.config.FieldPoses.redShootRight;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.config.FieldPoses;
import org.firstinspires.ftc.teamcode.config.Robot;
import org.firstinspires.ftc.teamcode.util.Alliance;

import java.util.logging.FileHandler;

@Autonomous
public class waitLeftShoot extends LinearOpMode {

    public static double shootTime = 3;
    public static boolean parkLeftToggle = true;

    public static double timeInput = 0;

    private ElapsedTime timeDelay = new ElapsedTime();

    final Alliance a = Alliance.RED;
    Robot r;
    ElapsedTime waitTime = new ElapsedTime();

    Pose start = FieldPoses.waitSecondShootStart;
//    Pose shootRight = redShootRight;
//    Pose preGarden = redPreGarden;
//    Pose intakeGarden = redIntakeGarden;
    Pose shootLeft = FieldPoses.redShootLeft;
//    Pose shootControl = FieldPoses.redShootControl;
    Pose parkRight = FieldPoses.redParkRight;
    Pose parkControl = FieldPoses.redParkControl;
    Pose parkLeft = FieldPoses.redParkLeft;

//    public PreLoadRight(Alliance alliance) {
//        this.a = alliance;
//    }

    private Path shootPreLoad() {
        return line(start, shootLeft).constant(start);
    }
//    private Path toGarden() {
//        return line(shootRight, preGarden).linear(start,preGarden);
//    }
//    private Path intakeGarden() {
//        return line(preGarden, intakeGarden).constant(preGarden);
//    }
//    private Path toRightShoot() {
//        return line(intakeGarden, shootRight).linear(intakeGarden,shootLeft);
//    }
//    private Path preLeftShoot() {
//        return line(shootRight, shootLeft).constant(shootLeft);
//    }
    private Path preParkLeft() {
        return curve(shootLeft, parkControl, parkLeft).linear(shootLeft, parkLeft);
    }

    private Path preParkRight() {
        return curve(shootLeft, parkControl, parkRight).linear(shootLeft, parkRight);
    }
    private Command shooterSpinUp = waitUntil(() -> r.s.atTarget());
    private Command shoot = Command.build()
            .setStart(() -> {
                r.i.spinIn();
                r.s.pollen();
                waitTime.reset();
            })
            .setDone(() -> waitTime.seconds() > shootTime)
            .setEnd(endCondition -> {
                r.s.closeHood();
                r.i.spinIdle();
            });
    private Command intakeRun = Command.build()
            .setStart(() -> r.i.spinIn())
            .setDone(() -> false)
            .setEnd(interupter -> r.i.spinIdle());
//    private Command shootWait = Command.build()
//            .setStart(() -> timeDelay.reset())
//            .setDone(() -> timeDelay.seconds() >= timeInput);


    @Override
    public void runOpMode() {
        r = new Robot(hardwareMap, a);

        if (a == Alliance.BLUE)
        {
            start = FieldPoses.mirror(start);
//            shootRight = FieldPoses.mirror(redShootRight);
            shootLeft = FieldPoses.mirror(redShootLeft);
//            preGarden = FieldPoses.mirror(redPreGarden);
//            intakeGarden = FieldPoses.mirror(redIntakeGarden);
//            shootControl = FieldPoses.mirror(redShootControl);
            parkRight = FieldPoses.mirror(redParkRight);
            parkControl = FieldPoses.mirror(redParkControl);
            parkLeft= FieldPoses.mirror(redParkLeft);
        }
        r.f.localizer.reset();
        r.f.setPose(start);
        Pose pose, targetPose;
        while (opModeInInit()) {
            if (gamepad1.aWasPressed())
                parkLeftToggle = !parkLeftToggle;

            if (gamepad1.dpadUpWasPressed())
                timeInput += 0.5;
            if (gamepad1.dpadUpWasPressed()) {
                timeInput -= 0.5;
                if (timeInput < 0)
                {
                    timeInput = 0;
                }

            }


            r.f.update();
            pose = r.f.pose();

            telemetry.addLine(String.format("Pos: X: %.2f, Y: %.2f, Yaw: %.2f", pose.x(),pose.y(),Math.toDegrees(pose.heading()) ));
            telemetry.addData("Parking Left", parkLeftToggle);
            telemetry.addData("Shoot Delay (s)", timeInput);
            telemetry.update();
        }
        waitForStart();
        schedule (
                sequential (
//                        shootWait,
                        follow(r.f, shootPreLoad()),
                        shoot,
                        waitMs(timeInput * 1000),
                        follow(r.f, parkLeftToggle ? preParkLeft() : preParkRight())
                )
        );
        while (opModeIsActive()) {
            r.periodic();
            Scheduler.execute();

            pose = r.f.pose();
            targetPose = r.f.currentPath() == null ? Pose.zero() : r.f.currentPath().endPose();
            telemetry.addLine(String.format("Pos: X: %.2f, Y: %.2f, Yaw: %.2f", pose.x(),pose.y(),Math.toDegrees(pose.heading()) ));
            telemetry.addLine(String.format("Target Pos: X: %.2f, Y: %.2f, Yaw: %.2f", targetPose.x(),targetPose.y(),Math.toDegrees(targetPose.heading()) ));
            telemetry.update();
        }
    }
}

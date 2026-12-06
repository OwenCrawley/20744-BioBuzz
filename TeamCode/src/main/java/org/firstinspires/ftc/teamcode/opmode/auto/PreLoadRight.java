//package org.firstinspires.ftc.teamcode.opmode.auto;
//
//import static com.pedropathing.api.Paths.curve;
//import static com.pedropathing.api.Paths.line;
//import static com.pedropathing.ivy.Scheduler.schedule;
//import static com.pedropathing.ivy.commands.Commands.waitUntil;
//import static com.pedropathing.ivy.pedro.PedroCommands.follow;
//
//import static org.firstinspires.ftc.teamcode.config.FieldPoses.redParkControl;
//import static org.firstinspires.ftc.teamcode.config.FieldPoses.redParkLeft;
//import static org.firstinspires.ftc.teamcode.config.FieldPoses.redParkRight;
//import static org.firstinspires.ftc.teamcode.config.FieldPoses.redShootControl;
//import static org.firstinspires.ftc.teamcode.config.FieldPoses.redShootLeft;
//import static org.firstinspires.ftc.teamcode.config.FieldPoses.redShootRight;
//
//import com.pedropathing.ivy.Command;
//import com.pedropathing.ivy.Scheduler;
//import com.pedropathing.math.Pose;
//import com.pedropathing.paths.Path;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//import org.firstinspires.ftc.teamcode.config.FieldPoses;
//import org.firstinspires.ftc.teamcode.config.Robot;
//import org.firstinspires.ftc.teamcode.opmode.TeleOpMain;
//import org.firstinspires.ftc.teamcode.util.Alliance;
//
//import java.io.File;
//import java.lang.reflect.Field;
//
//@Autonomous
//public class PreLoadRight extends OpMode{
//
//    public static double shootTime = 3;
//    public static boolean parkLeftToggle = true;
//
//    final Alliance a;
//    Robot r;
//    ElapsedTime waitTime = new ElapsedTime();
//
//    Pose start = FieldPoses.rightStartRed;
//    Pose shootRight = redShootRight;
//    Pose shootLeft = FieldPoses.redShootLeft;
//    Pose shootControl = FieldPoses.redShootControl;
//    Pose parkRight = FieldPoses.redParkRight;
//    Pose parkControl = FieldPoses.redParkControl;
//    Pose parkLeft = FieldPoses.redParkLeft;
//
//
//
//    public PreLoadRight(Alliance alliance) {
//        this.a = alliance;
//    }
//
//    private Path shootPreLoad() {
//        return line(start, shootRight).linear(start, shootRight);
//    }
//
//    private Path preLeftShoot() {
//        return curve(shootRight, shootControl, shootLeft).linear(shootRight, shootLeft);
//    }
//
//    private Path preParkLeft() {
//        return curve(shootLeft, parkControl, parkLeft).linear(shootLeft, parkLeft);
//    }
//
//    private Path preParkRight() {
//        return curve(shootLeft, parkControl, parkRight).linear(shootLeft, parkRight);
//    }
//    private Command shooterSpinUp = waitUntil(() -> r.s.atTarget());
//    private Command shoot = Command.build()
//            .setStart(() -> {
//                r.i.spinIn();
//                r.s.pollen();
//                waitTime.reset();
//            })
//            .setDone(() -> waitTime.seconds() > shootTime)
//            .setEnd(endCondition -> {
//                r.s.closeHood();
//                r.i.spinIdle();
//            });
//
//    @Override
//    public void init() {
//        r = new Robot(hardwareMap, a);
//
//        if( a == Alliance.BLUE)
//        {
//            start = FieldPoses.mirror(start);
//            shootRight = FieldPoses.mirror(redShootRight);
//            shootLeft = FieldPoses.mirror(redShootLeft);
//            shootControl = FieldPoses.mirror(redShootControl);
//            parkRight = FieldPoses.mirror(redParkRight);
//            parkControl = FieldPoses.mirror(redParkControl);
//            parkLeft= FieldPoses.mirror(redParkLeft);
//        }
//
//    }
//    @Override
//    public void init_loop() {
//        if (gamepad1.aWasPressed())
//            parkLeftToggle = !parkLeftToggle;
//
//        telemetry.addData("Parking Left", parkLeftToggle);
//        telemetry.update();
//    }
//    @Override
//    public void start() {
//        schedule (
//                follow(r.f,shootPreLoad()),
//                shooterSpinUp,
//                shoot,
//                follow(r.f, preLeftShoot()),
//                follow(r.f, parkLeftToggle ? preParkLeft() : preParkRight())
//        );
//    }
//
//    @Override
//    public void loop() {
//        r.periodic();
//        Scheduler.execute();
//    }
//}

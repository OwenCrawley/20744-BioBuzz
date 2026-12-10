package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static Follower create(HardwareMap h) {
         return new Follower(new PinpointLocalizer(h,localizerConfig), new Mecanum(h,driveConfig),new Foresight(foresightConfig));
//        return null;
    }

    public static MecanumConfig driveConfig = new MecanumConfig(
            c -> {
                c.frontLeftName.set("fl");
                c.backLeftName.set("bl");
                c.frontRightName.set("fr");
                c.backRightName.set("br");
                c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
                c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
            }
    );

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(1.0);
        c.yPodOffset.set(-3.5);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.5440143781499592);
                Controller secondaryTranslationalForward = Controller.proportional(0.20099877639450633);
                Controller primaryTranslationalLateral = Controller.proportional(0.46560907282857117);
                Controller secondaryTranslationalLateral = Controller.proportional(0.17203011110659633);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.015860157810343844));
                c.brake.set(Controller.proportionalFeedforward(0.013481134138792266));

                c.headingFeedback.set(Controller.proportional(5.646186200249797));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06235827918354218, 0.0043587393305166465));

                c.linearBrakeCoefficients.set(Matrix.diag(0.09111811663086342, 0.3179939555118064));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0010900755960265348, -0.0035249098733177806));

                c.maxAchievableForwardVelocity.set(49.849710554738756);
                c.maxAchievableStrafeVelocity.set(41.53752943683055);
                c.naturalForwardDeceleration.set(48.41891862472227);
                c.naturalStrafeDeceleration.set(70.04745747712217);
            }
    );
}
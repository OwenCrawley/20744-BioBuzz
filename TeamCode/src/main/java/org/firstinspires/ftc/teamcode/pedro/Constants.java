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
                Controller primaryTranslationalForward = Controller.proportional(-13454.628477151373);
                Controller secondaryTranslationalForward = Controller.proportional(-4971.125708013254);
                Controller primaryTranslationalLateral = Controller.proportional(0.46560907282857117);
                Controller secondaryTranslationalLateral = Controller.proportional(0.17203011110659633);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(18.685337700122194));
                c.brake.set(Controller.proportionalFeedforward(15.882537045103865));

                c.headingFeedback.set(Controller.proportional(4.701594297079444));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.02437643065527476, 0.01012486380138883));

                c.linearBrakeCoefficients.set(Matrix.diag(0.2721786481361999, 0.07069480370267875));
                c.quadraticBrakeCoefficients.set(Matrix.diag(-0.004735917993509817, 0.0017945270629462185));

                c.maxAchievableForwardVelocity.set(44.80151493415404);
                c.maxAchievableStrafeVelocity.set(51.32869509239625);
                c.naturalForwardDeceleration.set(56.65326422757178);
                c.naturalStrafeDeceleration.set(72.26049397357139);
            }
    );
}
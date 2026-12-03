/*
 * Fișier nou:
 * - OpMode autonom `Leave and Park` cu Pedro Pathing pentru toate cele 4 poziții de start (`RED/BLUE` x `CLOSE/FAR`).
 * - De ce: Să existe un Auto de competiție care iese din zona de start, ocolește structura centrală (hives) și parchează în zona alianței.
 * - Înainte vs Acum: Înainte existau doar path-uri de test în `OpModes/Testing/`; acum există un Auto configurabil din `ConfigMode`.
 */
package org.firstinspires.ftc.teamcode.OpModes;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Pedro.Constants;
import org.firstinspires.ftc.teamcode.Util.RobotConfig;
import org.firstinspires.ftc.teamcode.Util.World;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@Autonomous(name = "Leave and Park", group = "Competition")
public class LeaveAndParkAuto extends LinearOpMode {

    private static final double RED_PARK_X = 9.0;
    private static final double RED_PARK_Y = 95.0;
    private static final double BLUE_PARK_X = 135.0;
    private static final double BLUE_PARK_Y = 49.0;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private Pose getStartPose() {
        double heading = (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED
                && RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE)
                || (RobotConfig.ALLIANCE == RobotConfig.Alliance.BLUE
                && RobotConfig.START_POSITION == RobotConfig.StartPosition.FAR)
                ? 90.0
                : -90.0;

        return poseFactory.of(World.getStartX(), World.getStartY(), heading);
    }

    private Pose getParkPose(Pose start) {
        if (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED) {
            return poseFactory.of(RED_PARK_X, RED_PARK_Y, start.heading());
        }
        return poseFactory.of(BLUE_PARK_X, BLUE_PARK_Y, start.heading());
    }

    private Pose getAvoidControlPose(Pose start) {
        // Punct de control pe lateralul terenului ca să ocolească structura din mijloc (hives)
        if (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED) {
            double controlY = start.y() < 72.0 ? 35.0 : 115.0;
            return poseFactory.of(18.0, controlY, 0.0);
        }
        double controlY = start.y() < 72.0 ? 29.0 : 109.0;
        return poseFactory.of(126.0, controlY, 0.0);
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();

        Follower follower = Constants.create(hardwareMap);

        Pose start = getStartPose();
        Pose control = getAvoidControlPose(start);
        Pose park = getParkPose(start);
        Path leaveAndPark = Paths.curve(start, control, park).constant(park);

        follower.setPose(start);
        follower.update();

        telemetry.addData("Alliance", RobotConfig.ALLIANCE);
        telemetry.addData("StartPosition", RobotConfig.START_POSITION);
        telemetry.addData("Start", "(%.1f, %.1f, %.0f°)", start.x(), start.y(), Math.toDegrees(start.heading()));
        telemetry.addData("Park", "(%.1f, %.1f)", park.x(), park.y());
        telemetry.update();

        waitForStart();
        if (isStopRequested()) return;

        schedule(follow(follower, leaveAndPark));

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", Math.toDegrees(follower.pose().heading()));
            if (follower.currentPath() != null) {
                telemetry.addData("Remaining", follower.distanceToEndpoint());
            }
            telemetry.update();
        }
    }
}

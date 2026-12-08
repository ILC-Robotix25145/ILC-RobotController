package org.firstinspires.ftc.teamcode.OpModes;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.api.Paths;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Pedro.Constants;
import org.firstinspires.ftc.teamcode.Global.RobotConfig;
import org.firstinspires.ftc.teamcode.Global.World;

@Configurable
@Autonomous(name = "Main Auto")
public class MainAuto extends LinearOpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private static final double[] BLUE_FAR_LEAVE = {95, 22, 90};
    private static final double[] BLUE_FAR_PARK  = {132, 22, 90};
    private static final double[] BLUE_CLOSE_LEAVE = {112, 115, -90};
    private static final double[] BLUE_CLOSE_PARK = {131, 42, -90};

    private static final double[] RED_FAR_LEAVE = {49, 120, -90};
    private static final double[] RED_FAR_PARK = {12, 120, -90};
    private static final double[] RED_CLOSE_LEAVE  = {30, 25, 90};
    private static final double[] RED_CLOSE_PARK = {13, 95, 90};

    public static boolean shouldPark = true;

    private Pose pose(double[] p) {
        return poseFactory.of(p[0], p[1], p[2]);
    }

    private Pose start, leave, park;

    private void buildPoses() {
        start = poseFactory.of(World.getStartX(), World.getStartY(), World.getStartHeadingDeg());

        boolean red = RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.RED;
        boolean close = RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE;

        if (red) {
            leave = pose(close ? RED_CLOSE_LEAVE : RED_FAR_LEAVE);
            park  = pose(close ? RED_CLOSE_PARK  : RED_FAR_PARK);
        } else {
            leave = pose(close ? BLUE_CLOSE_LEAVE : BLUE_FAR_LEAVE);
            park  = pose(close ? BLUE_CLOSE_PARK  : BLUE_FAR_PARK);
        }
    }

    public Command autoRoutine() {
        if (shouldPark) {
            return sequential(
                    follow(follower, leavePath()),
                    follow(follower, parkPath())
            );
        }

        return follow(follower, leavePath());
    }

    @Override
    public void runOpMode() {
        World.clearEndPose();
        Scheduler.reset();
        buildPoses();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            World.saveEndPose(follower.pose().x(), follower.pose().y(), follower.pose().heading());

            telemetry.addData("alliance", RobotConfig.Match.ALLIANCE);
            telemetry.addData("start", RobotConfig.Match.START_POSITION);
            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }
            telemetry.update();
        }
    }

    private Path leavePath() { return Paths.line(start, leave).constant(leave); }
    private Path parkPath()  { return Paths.line(leave, park).constant(park); }

}

package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.triggers.CommandGamepad;
import dev.nextftc.robot.triggers.Trigger;

import org.firstinspires.ftc.teamcode.subsystem.*;
import org.firstinspires.ftc.teamcode.util.AutoToTeleopPoseStorage;
import org.firstinspires.ftc.teamcode.util.FieldState;

import static com.pedropathing.ivy.commands.Commands.*;
import static dev.nextftc.units.Units.RotationsPerMinute;
import static org.firstinspires.ftc.teamcode.util.Constants.TurretConstants.POLLEN_BLUE_GARDEN_ZERO_DEG;
import static org.firstinspires.ftc.teamcode.util.Constants.TurretConstants.POLLEN_BLUE_LOADING_ZERO_DEG;

@NextTeleop(name = "Grayson BLUE")
public class AutoTrackingBlue extends NextOpMode {

    private final BaseRobot robot;

    public double shooterMultiplier = 1.0;

    private TurretsSubsystem.TurretState state;

    private double x = 0;
    private double y = 0;
    private double heading = 0;

    public AutoTrackingBlue(BaseRobot robot) {
        super(robot);
        this.robot = robot;
    }

    // Relocalize robot
    private Command relocalize() {
        return instant(() -> {

            robot.getFollower().stop();

            Pose cornerPose = new Pose(
                    134,
                    8,
                    Math.toRadians(90)
            );

            x = 134;
            y = 8;
            heading = Math.toRadians(90);

            robot.getFollower().setPose(cornerPose);
        });
    }

    @Override
    public void start() {


        // Get initial pose
        x = robot.getFollower().pose().x();
        y = robot.getFollower().pose().y();
        heading = robot.getFollower().pose().heading();

        // Set alliance
        robot.fieldState.setAlliance(FieldState.Alliance.BLUE);

        robot.getFollower().stop();

        robot.flower.setPose(FlowerSubsystem.FlowerState.UP);

        Trigger.Companion.getDefaultEventLoop().clear();

        CommandGamepad g1 = new CommandGamepad(gamepad1);
        CommandGamepad g2 = new CommandGamepad(gamepad2);



        state = TurretsSubsystem.TurretState.MANUAL2;

        robot.init().schedule();


        // Restore autonomous ending pose
        robot.getFollower().setPose(
                AutoToTeleopPoseStorage.getEndPoseOr(
                        new Pose(x, y, heading)
                )
        );

        robot.turrets.setState(
                TurretsSubsystem.TurretState.OFF
        ).schedule();

        state = TurretsSubsystem.TurretState.OFF;



        // -------------------------
        // INTAKE
        // -------------------------

        g1.rightBumper().onTrue(
                robot.intake.setSpeed(IntakeSubsystem.IntakeState.FORWARD)
        );

        g1.rightBumper().onTrue(
                robot.transfer.setSpeed(TransferSubsystem.TransferState.REVERSE)
        );

        g1.rightBumper().onFalse(
                robot.intake.setSpeed(IntakeSubsystem.IntakeState.OFF)
        );

        g1.rightBumper().onFalse(
                robot.transfer.setSpeed(TransferSubsystem.TransferState.OFF)
        );

        g1.leftBumper().onTrue(
                robot.intake.setSpeed(IntakeSubsystem.IntakeState.REVERSE)
        );

        g1.leftBumper().onTrue(
                robot.transfer.setSpeed(TransferSubsystem.TransferState.REVERSE)
        );

        g1.leftBumper().onFalse(
                robot.intake.setSpeed(IntakeSubsystem.IntakeState.OFF)
        );

        g1.leftBumper().onFalse(
                robot.transfer.setSpeed(TransferSubsystem.TransferState.OFF)
        );

        g2.y().onTrue(
                instant(() -> state = TurretsSubsystem.TurretState.MANUAL2)
        );
        g2.a().onTrue(
                instant(() -> state = TurretsSubsystem.TurretState.AUTO)
        );


        // -------------------------
        // SHOOTER VELOCITY ADJUSTMENT
        // -------------------------

        g1.dpadUp().onTrue(
                instant(() -> shooterMultiplier += 0.015)
        );

        g1.dpadDown().onTrue(
                instant(() -> shooterMultiplier += 0.015)
        );

        g1.dpadRight().onTrue(
                instant(() -> shooterMultiplier = 1000.0)
        );
        g1.dpadLeft().onTrue(
                instant(() -> shooterMultiplier = 1.0)
        );

        // -------------------------
        // FLOWER
        // -------------------------

        g1.a().onTrue(
                robot.flower.setPose(FlowerSubsystem.FlowerState.DOWN)
        );

        g1.y().onTrue(
                robot.flower.setPose(FlowerSubsystem.FlowerState.UP)
        );

        // -------------------------
        // RELOCALIZATION
        // -------------------------

        g1.b().onTrue(relocalize());

        g1.b().onTrue(
                instant(() -> state = TurretsSubsystem.TurretState.AUTO)
        );

        // -------------------------
        // AUTOMATIC TURRET TRACKING
        // -------------------------

        g1.leftTrigger().isOver(0.1).onTrue(
                instant(() -> robot.turrets.setTurretState(state))
        );

        g1.leftTrigger().isOver(0.2).onFalse(
                robot.turrets.setState(TurretsSubsystem.TurretState.OFF)
        );

        // -------------------------
        // SHOOTING
        // -------------------------

        g1.rightTrigger().isOver(0.2).onTrue(
                robot.intake.setSpeed(IntakeSubsystem.IntakeState.SHOOT)
        );

        g1.rightTrigger().isOver(0.2).onTrue(
                robot.transfer.setSpeed(TransferSubsystem.TransferState.SHOOT)
        );

        g1.leftTrigger().isOver(0.2).onTrue(
                robot.shooters.setState(ShootersSubsystem.ShooterState.CLOSE)
        );

        g1.leftTrigger().isOver(0.2).onFalse(
                robot.shooters.setState(ShootersSubsystem.ShooterState.OFF)
        );

        g1.rightTrigger().isOver(0.2).onFalse(
                robot.intake.setSpeed(IntakeSubsystem.IntakeState.OFF)
        );

        g1.rightTrigger().isOver(0.2).onFalse(
                robot.transfer.setSpeed(TransferSubsystem.TransferState.OFF)
        );

        //change offsets
        //figure out which way

        g2.dpadUp().onTrue(
                instant(() -> {
                    if (y > 70) {
                        robot.turrets.changeBlueGardenOffsets(-2);
                    } else {
                        robot.turrets.changeBlueLZOffsets(2);
                    }
                })
        );

        g2.dpadDown().onTrue(
                instant(() -> {
                    if (y > 70) {
                        robot.turrets.changeBlueGardenOffsets(2);
                    } else {
                        robot.turrets.changeBlueLZOffsets(-2);
                    }
                })
        );

    }

        @Override
        public void periodic() {

        // -------------------------
        // SHOOTER MULTIPLIER
        // -------------------------

        robot.shooters.multiply(shooterMultiplier);

        // -------------------------
        // DRIVE
        // -------------------------

        ManualDrive.driveOrHold(
                robot.getFollower(),
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x
        );

        robot.getFollower().update();

        // -------------------------
        // ROBOT POSITION
        // -------------------------

        Pose robotPose = robot.getFollower().pose();

        x = robotPose.x();
        y = robotPose.y();
        heading = Math.toDegrees(robotPose.heading());

        // -------------------------
        // AUTOMATIC SCORING SIDE
        // -------------------------

        if (y > 70) {

            robot.fieldState.setGoalSide(
                    FieldState.GoalSide.GARDEN
            );

        } else {

            robot.fieldState.setGoalSide(
                    FieldState.GoalSide.LOADING_ZONE
            );
        }

        // -------------------------
        // TELEMETRY
        // -------------------------

        telemetry.addData("Alliance", robot.fieldState.getAlliance());

        telemetry.addData("Robot X", x);
        telemetry.addData("Robot Y", y);
        telemetry.addData("Robot Heading", heading);

        telemetry.addData(
                "Scoring Side",
                robot.fieldState.getGoalSide()
        );

        telemetry.addData(
                "Shooter Multiplier",
                shooterMultiplier
        );

            telemetry.addData(
                    " garden Offset",
                    POLLEN_BLUE_GARDEN_ZERO_DEG
            );
            telemetry.addData(
                    " loading zone Offset",
                    POLLEN_BLUE_LOADING_ZERO_DEG
            );

        telemetry.addData(
                "Turret Degrees",
                robot.turrets.getPollenTurretTargetAngle()
        );

        telemetry.addData(
                "state",
                robot.turrets.getTurretState()
        );
        telemetry.addData(
                "state variable", state
        );

        telemetry.addData(
                "Nectar Motor Velocity",
                robot.getShooter()
                        .getNectarShooter()
                        .getEncoderVelocity()
                        .into(RotationsPerMinute)
        );

        telemetry.addData(
                "Pollen Motor Velocity",
                robot.getShooter()
                        .getPollenShooter()
                        .getEncoderVelocity()
                        .into(RotationsPerMinute)
        );

        telemetry.update();
    }

    @Override
    public void end() {

        AutoToTeleopPoseStorage.clear();
    }
}
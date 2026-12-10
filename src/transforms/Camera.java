package transforms;

public class Camera {

    private Vec3D position;
    private double azimuth;
    private double zenith;
    private final double moveSpeed;
    private final double turnSpeed;
    private final double sensitivity;

    public Camera() {
        this(new Vec3D(0, 2.5, 8), Math.PI, 0, 0.15, 0.05, 0.005);
    }

    public Camera(Vec3D position, double azimuth, double zenith, double moveSpeed, double turnSpeed, double sensitivity) {
        this.position = position;
        this.azimuth = azimuth;
        this.zenith = zenith;
        this.moveSpeed = moveSpeed;
        this.turnSpeed = turnSpeed;
        this.sensitivity = sensitivity;
        clampZenith();
    }

    public Mat4 getViewMatrix() {
        return Mat4.lookAt(position, position.add(getViewVector()), new Vec3D(0, 1, 0));
    }

    public Vec3D getViewVector() {
        double cosZenith = Math.cos(zenith);
        return new Vec3D(
                Math.sin(azimuth) * cosZenith,
                Math.sin(zenith),
                Math.cos(azimuth) * cosZenith
        );
    }

    public Vec3D getRightVector() {
        return getViewVector().cross(new Vec3D(0, 1, 0)).normalized().orElse(new Vec3D(1, 0, 0));
    }

    public void forward() {
        position = position.add(getViewVector().mul(moveSpeed));
    }

    public void backward() {
        position = position.sub(getViewVector().mul(moveSpeed));
    }

    public void left() {
        position = position.sub(getRightVector().mul(moveSpeed));
    }

    public void right() {
        position = position.add(getRightVector().mul(moveSpeed));
    }

    public void up() {
        position = position.add(new Vec3D(0, moveSpeed, 0));
    }

    public void down() {
        position = position.sub(new Vec3D(0, moveSpeed, 0));
    }

    public void turnLeft() {
        azimuth += turnSpeed;
    }

    public void turnRight() {
        azimuth -= turnSpeed;
    }

    public void addAzimuth(double deltaPixels) {
        azimuth += deltaPixels * sensitivity;
    }

    public void addZenith(double deltaPixels) {
        zenith -= deltaPixels * sensitivity;
        clampZenith();
    }

    private void clampZenith() {
        double limit = Math.PI / 2.0 - 0.05;
        if (zenith > limit) {
            zenith = limit;
        } else if (zenith < -limit) {
            zenith = -limit;
        }
    }

    public Vec3D getPosition() {
        return position;
    }
}

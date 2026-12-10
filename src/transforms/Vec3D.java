package transforms;

import java.util.Locale;
import java.util.Optional;

public class Vec3D {

    public final double x;
    public final double y;
    public final double z;

    public Vec3D() {
        this(0, 0, 0);
    }

    public Vec3D(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3D add(Vec3D v) {
        return new Vec3D(x + v.x, y + v.y, z + v.z);
    }

    public Vec3D sub(Vec3D v) {
        return new Vec3D(x - v.x, y - v.y, z - v.z);
    }

    public Vec3D mul(double t) {
        return new Vec3D(x * t, y * t, z * t);
    }

    public double dot(Vec3D v) {
        return x * v.x + y * v.y + z * v.z;
    }

    public Vec3D cross(Vec3D v) {
        return new Vec3D(
                y * v.z - z * v.y,
                z * v.x - x * v.z,
                x * v.y - y * v.x
        );
    }

    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public Optional<Vec3D> normalized() {
        double len = length();
        if (len < 1e-12) {
            return Optional.empty();
        }
        return Optional.of(mul(1.0 / len));
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "Vec3D(%.3f, %.3f, %.3f)", x, y, z);
    }
}

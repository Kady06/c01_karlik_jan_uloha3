package transforms;

import java.util.Locale;
import java.util.Optional;

public class Point3D {

    public final double x;
    public final double y;
    public final double z;
    public final double w;

    public Point3D() {
        this(0, 0, 0, 1);
    }

    public Point3D(double x, double y, double z) {
        this(x, y, z, 1);
    }

    public Point3D(double x, double y, double z, double w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Point3D(Vec3D v) {
        this(v.x, v.y, v.z, 1);
    }

    public Point3D mul(Mat4 m) {
        return m.mul(this);
    }

    public Point3D mul(double t) {
        return new Point3D(x * t, y * t, z * t, w * t);
    }

    public Point3D add(Point3D p) {
        return new Point3D(x + p.x, y + p.y, z + p.z, w + p.w);
    }

    public Optional<Vec3D> dehomog() {
        if (Math.abs(w) < 1e-12) {
            return Optional.empty();
        }
        return Optional.of(new Vec3D(x / w, y / w, z / w));
    }

    public Vec3D ignoreW() {
        return new Vec3D(x, y, z);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "Point3D(%.3f, %.3f, %.3f, %.3f)", x, y, z, w);
    }
}

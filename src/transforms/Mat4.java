package transforms;

public class Mat4 {

    protected final double[] mat = new double[16];

    public Mat4() {

    }

    public Mat4(Mat4 m) {
        System.arraycopy(m.mat, 0, mat, 0, 16);
    }

    public Mat4(double[] values) {
        System.arraycopy(values, 0, mat, 0, Math.min(16, values.length));
    }

    public static Mat4 identity() {
        Mat4 m = new Mat4();
        m.mat[0] = 1;
        m.mat[5] = 1;
        m.mat[10] = 1;
        m.mat[15] = 1;
        return m;
    }

    public static Mat4 translate(double tx, double ty, double tz) {
        Mat4 m = identity();
        m.mat[12] = tx;
        m.mat[13] = ty;
        m.mat[14] = tz;
        return m;
    }

    public static Mat4 scale(double sx, double sy, double sz) {
        Mat4 m = identity();
        m.mat[0] = sx;
        m.mat[5] = sy;
        m.mat[10] = sz;
        return m;
    }

    public static Mat4 scale(double s) {
        return scale(s, s, s);
    }

    public static Mat4 rotateX(double angleRad) {
        Mat4 m = identity();
        double c = Math.cos(angleRad);
        double s = Math.sin(angleRad);
        m.mat[5] = c;
        m.mat[6] = s;
        m.mat[9] = -s;
        m.mat[10] = c;
        return m;
    }

    public static Mat4 rotateY(double angleRad) {
        Mat4 m = identity();
        double c = Math.cos(angleRad);
        double s = Math.sin(angleRad);
        m.mat[0] = c;
        m.mat[2] = -s;
        m.mat[8] = s;
        m.mat[10] = c;
        return m;
    }

    public static Mat4 rotateZ(double angleRad) {
        Mat4 m = identity();
        double c = Math.cos(angleRad);
        double s = Math.sin(angleRad);
        m.mat[0] = c;
        m.mat[1] = s;
        m.mat[4] = -s;
        m.mat[5] = c;
        return m;
    }


    public static Mat4 perspective(double fovYRad, double aspect, double zNear, double zFar) {
        Mat4 m = new Mat4();
        double f = 1.0 / Math.tan(fovYRad / 2.0);
        m.mat[0] = f / aspect;
        m.mat[5] = f;
        m.mat[10] = (zFar + zNear) / (zNear - zFar);
        m.mat[11] = -1;
        m.mat[14] = (2 * zFar * zNear) / (zNear - zFar);
        return m;
    }


    public static Mat4 ortho(double left, double right, double bottom, double top, double zNear, double zFar) {
        Mat4 m = identity();
        m.mat[0] = 2.0 / (right - left);
        m.mat[5] = 2.0 / (top - bottom);
        m.mat[10] = -2.0 / (zFar - zNear);
        m.mat[12] = -(right + left) / (right - left);
        m.mat[13] = -(top + bottom) / (top - bottom);
        m.mat[14] = -(zFar + zNear) / (zFar - zNear);
        return m;
    }


    public static Mat4 lookAt(Vec3D eye, Vec3D target, Vec3D up) {
        Vec3D f = target.sub(eye).normalized().orElse(new Vec3D(0, 0, -1));
        Vec3D s = f.cross(up).normalized().orElse(new Vec3D(1, 0, 0));
        Vec3D u = s.cross(f);

        Mat4 m = identity();
        m.mat[0] = s.x;
        m.mat[4] = s.y;
        m.mat[8] = s.z;
        m.mat[1] = u.x;
        m.mat[5] = u.y;
        m.mat[9] = u.z;
        m.mat[2] = -f.x;
        m.mat[6] = -f.y;
        m.mat[10] = -f.z;
        m.mat[12] = -s.dot(eye);
        m.mat[13] = -u.dot(eye);
        m.mat[14] = f.dot(eye);
        return m;
    }

    public Mat4 mul(Mat4 other) {
        Mat4 result = new Mat4();
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                double sum = 0;
                for (int k = 0; k < 4; k++) {
                    sum += mat[k * 4 + row] * other.mat[col * 4 + k];
                }
                result.mat[col * 4 + row] = sum;
            }
        }
        return result;
    }

    public Point3D mul(Point3D p) {
        return new Point3D(
                mat[0] * p.x + mat[4] * p.y + mat[8] * p.z + mat[12] * p.w,
                mat[1] * p.x + mat[5] * p.y + mat[9] * p.z + mat[13] * p.w,
                mat[2] * p.x + mat[6] * p.y + mat[10] * p.z + mat[14] * p.w,
                mat[3] * p.x + mat[7] * p.y + mat[11] * p.z + mat[15] * p.w
        );
    }

    public Vec3D mulDirection(Vec3D v) {
        return new Vec3D(
                mat[0] * v.x + mat[4] * v.y + mat[8] * v.z,
                mat[1] * v.x + mat[5] * v.y + mat[9] * v.z,
                mat[2] * v.x + mat[6] * v.y + mat[10] * v.z
        );
    }

    public double get(int row, int col) {
        return mat[col * 4 + row];
    }
}

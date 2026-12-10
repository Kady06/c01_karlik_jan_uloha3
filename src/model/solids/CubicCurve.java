package model.solids;

import model.Solid;
import transforms.Point3D;

public class CubicCurve extends Solid {

    public enum Type {
        BEZIER, FERGUSON, COONS
    }

    private static final double[][] MATRIX_BEZIER = {
            {-1, 3, -3, 1},
            {3, -6, 3, 0},
            {-3, 3, 0, 0},
            {1, 0, 0, 0}
    };

    private static final double[][] MATRIX_FERGUSON = {
            {2, -2, 1, 1},
            {-3, 3, -2, -1},
            {0, 0, 1, 0},
            {1, 0, 0, 0}
    };

    private static final double[][] MATRIX_COONS = {
            {-0.5, 1.5, -1.5, 0.5},
            {1.0, -2.5, 2.0, -0.5},
            {-0.5, 0.0, 0.5, 0.0},
            {0.0, 1.0, 0.0, 0.0}
    };

    private final Point3D[] controls = new Point3D[4];
    private Type type;
    private int precision;

    public CubicCurve(Type type, int precision) {
        super("Kubika", 0xffee55);
        this.type = type;
        this.precision = Math.max(4, precision);

        controls[0] = Cube.VERTEX_A;
        controls[3] = Cube.VERTEX_G;
        controls[1] = new Point3D(-1.2, 1.8, -0.3);
        controls[2] = new Point3D(0.4, -1.4, 1.6);

        applyTypeColor();
        rebuild();
        setTranslation(0, 0.5, -3.5);
    }

    public void setType(Type type) {
        this.type = type;
        applyTypeColor();
        rebuild();
    }

    public Type getType() {
        return type;
    }

    public void cycleType() {
        Type[] values = Type.values();
        setType(values[(type.ordinal() + 1) % values.length]);
    }

    public void setPrecision(int precision) {
        this.precision = Math.max(2, Math.min(200, precision));
        rebuild();
    }

    public int getPrecision() {
        return precision;
    }

    public void changePrecision(int delta) {
        setPrecision(precision + delta);
    }

    public String getDisplayName() {
        return "Kubika " + type.name() + " (n=" + precision + ")";
    }

    private void applyTypeColor() {
        this.color = switch (type) {
            case BEZIER -> 0xffee55;
            case FERGUSON -> 0x88ff88;
            case COONS -> 0xff88ff;
        };
    }

    private void rebuild() {
        vertexBuffer.clear();
        indexBuffer.clear();

        for (int i = 0; i <= precision; i++) {
            double t = i / (double) precision;
            vertexBuffer.add(evaluate(t));
            if (i > 0) {
                addEdge(i - 1, i);
            }
        }

        int base = vertexBuffer.size();
        for (Point3D c : controls) {
            vertexBuffer.add(c);
        }
        addEdge(base, base + 1);
        addEdge(base + 1, base + 2);
        addEdge(base + 2, base + 3);
    }

    private Point3D evaluate(double t) {
        double[][] matrix = switch (type) {
            case BEZIER -> MATRIX_BEZIER;
            case FERGUSON -> MATRIX_FERGUSON;
            case COONS -> MATRIX_COONS;
        };

        Point3D[] geometry = geometryVector();
        double[] T = {t * t * t, t * t, t, 1.0};
        double[] coeffs = mulRowMat(T, matrix);

        return new Point3D(
                coeffs[0] * geometry[0].x + coeffs[1] * geometry[1].x + coeffs[2] * geometry[2].x + coeffs[3] * geometry[3].x,
                coeffs[0] * geometry[0].y + coeffs[1] * geometry[1].y + coeffs[2] * geometry[2].y + coeffs[3] * geometry[3].y,
                coeffs[0] * geometry[0].z + coeffs[1] * geometry[1].z + coeffs[2] * geometry[2].z + coeffs[3] * geometry[3].z
        );
    }

    private Point3D[] geometryVector() {
        if (type == Type.FERGUSON) {
            Point3D p0 = controls[0];
            Point3D p1 = controls[3];
            Point3D t0 = new Point3D(
                    controls[1].x - controls[0].x,
                    controls[1].y - controls[0].y,
                    controls[1].z - controls[0].z
            );
            Point3D t1 = new Point3D(
                    controls[3].x - controls[2].x,
                    controls[3].y - controls[2].y,
                    controls[3].z - controls[2].z
            );
            return new Point3D[]{p0, p1, t0, t1};
        }
        return new Point3D[]{controls[0], controls[1], controls[2], controls[3]};
    }

    private static double[] mulRowMat(double[] row, double[][] matrix) {
        double[] result = new double[4];
        for (int j = 0; j < 4; j++) {
            double sum = 0;
            for (int i = 0; i < 4; i++) {
                sum += row[i] * matrix[i][j];
            }
            result[j] = sum;
        }
        return result;
    }
}

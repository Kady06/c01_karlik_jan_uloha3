package model.solids;

import model.Solid;
import transforms.Point3D;

public class BezierCurve extends Solid {

    private final Point3D[] controls = new Point3D[4];
    private int precision;

    public BezierCurve(int precision) {
        super("Bézier", 0xffee55);
        this.precision = Math.max(4, precision);

        controls[0] = new Point3D(-1.5, 0.2, -2.5);
        controls[1] = new Point3D(-0.5, 2.0, -1.0);
        controls[2] = new Point3D(0.8, -0.5, 0.5);
        controls[3] = new Point3D(1.8, 1.5, 2.0);

        rebuild();
        setTranslation(0, 0.5, -3);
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

    private void rebuild() {
        vertexBuffer.clear();
        indexBuffer.clear();

        for (int i = 0; i <= precision; i++) {
            double t = i / (double) precision;
            vertexBuffer.add(bezier(t));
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

    private Point3D bezier(double t) {
        double u = 1 - t;
        double b0 = u * u * u;
        double b1 = 3 * u * u * t;
        double b2 = 3 * u * t * t;
        double b3 = t * t * t;
        return new Point3D(
                b0 * controls[0].x + b1 * controls[1].x + b2 * controls[2].x + b3 * controls[3].x,
                b0 * controls[0].y + b1 * controls[1].y + b2 * controls[2].y + b3 * controls[3].y,
                b0 * controls[0].z + b1 * controls[1].z + b2 * controls[2].z + b3 * controls[3].z
        );
    }
}

package renderer;

import model.Solid;
import model.solids.Axes;
import model.solids.Gizmo;
import rasterize.LineRasterizer;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

import java.util.List;
import java.util.Optional;

public class WireRenderer {

    private final LineRasterizer lineRasterizer;
    private final int width;
    private final int height;

    public WireRenderer(LineRasterizer lineRasterizer, int width, int height) {
        this.lineRasterizer = lineRasterizer;
        this.width = width;
        this.height = height;
    }

    public void render(Solid solid, Mat4 view, Mat4 projection) {
        render(solid, view, projection, solid.getColor());
    }

    public void render(Solid solid, Mat4 view, Mat4 projection, int overrideColor) {
        Mat4 mvp = projection.mul(view.mul(solid.getModel()));
        List<Point3D> vertices = solid.getVertexBuffer();
        List<Integer> indices = solid.getIndexBuffer();

        for (int e = 0; e < indices.size(); e += 2) {
            int i1 = indices.get(e);
            int i2 = indices.get(e + 1);
            Point3D a = mvp.mul(vertices.get(i1));
            Point3D b = mvp.mul(vertices.get(i2));

            int color = overrideColor;
            if (solid instanceof Axes axes) {
                color = axes.getAxisColor(e / 2);
            } else if (solid instanceof Gizmo gizmo) {
                color = gizmo.getAxisColor(e / 2);
            }

            drawClippedEdge(a, b, color);
        }
    }

    public int pickSolid(List<Solid> solids, Mat4 view, Mat4 projection, int mouseX, int mouseY, double maxDist) {
        int bestIndex = -1;
        double bestDist = maxDist;

        for (int s = 0; s < solids.size(); s++) {
            Solid solid = solids.get(s);
            Mat4 mvp = projection.mul(view.mul(solid.getModel()));
            List<Point3D> vertices = solid.getVertexBuffer();
            List<Integer> indices = solid.getIndexBuffer();

            for (int e = 0; e < indices.size(); e += 2) {
                Optional<int[]> screen = projectEdge(
                        mvp.mul(vertices.get(indices.get(e))),
                        mvp.mul(vertices.get(indices.get(e + 1)))
                );
                if (screen.isEmpty()) {
                    continue;
                }
                int[] p = screen.get();
                double dist = distanceToSegment(mouseX, mouseY, p[0], p[1], p[2], p[3]);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestIndex = s;
                }
            }
        }
        return bestIndex;
    }

    private Optional<int[]> projectEdge(Point3D a, Point3D b) {
        final double eps = 1e-4;
        boolean aVisible = a.w > eps;
        boolean bVisible = b.w > eps;
        if (!aVisible && !bVisible) {
            return Optional.empty();
        }

        Point3D p1 = a;
        Point3D p2 = b;
        if (!aVisible) {
            p1 = clipToPositiveW(a, b, eps);
        } else if (!bVisible) {
            p2 = clipToPositiveW(b, a, eps);
        }

        Optional<Vec3D> d1 = p1.dehomog();
        Optional<Vec3D> d2 = p2.dehomog();
        if (d1.isEmpty() || d2.isEmpty()) {
            return Optional.empty();
        }

        Vec3D v1 = d1.get();
        Vec3D v2 = d2.get();
        if (outOfNdc(v1) && outOfNdc(v2)) {
            return Optional.empty();
        }

        return Optional.of(new int[]{
                toScreenX(v1.x), toScreenY(v1.y),
                toScreenX(v2.x), toScreenY(v2.y)
        });
    }

    private double distanceToSegment(int px, int py, int x1, int y1, int x2, int y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        if (dx == 0 && dy == 0) {
            return Math.hypot(px - x1, py - y1);
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
        t = Math.max(0, Math.min(1, t));
        double projX = x1 + t * dx;
        double projY = y1 + t * dy;
        return Math.hypot(px - projX, py - projY);
    }



    private void drawClippedEdge(Point3D a, Point3D b, int color) {
        final double eps = 1e-4;

        boolean aVisible = a.w > eps;
        boolean bVisible = b.w > eps;

        if (!aVisible && !bVisible) {
            return;
        }

        Point3D p1 = a;
        Point3D p2 = b;

        if (!aVisible) {
            p1 = clipToPositiveW(a, b, eps);
        } else if (!bVisible) {
            p2 = clipToPositiveW(b, a, eps);
        }

        Optional<Vec3D> d1 = p1.dehomog();
        Optional<Vec3D> d2 = p2.dehomog();
        if (d1.isEmpty() || d2.isEmpty()) {
            return;
        }

        Vec3D v1 = d1.get();
        Vec3D v2 = d2.get();


        if (outOfNdc(v1) && outOfNdc(v2)) {
            return;
        }

        int x1 = toScreenX(v1.x);
        int y1 = toScreenY(v1.y);
        int x2 = toScreenX(v2.x);
        int y2 = toScreenY(v2.y);

        lineRasterizer.rasterize(x1, y1, x2, y2, color);
    }

    private Point3D clipToPositiveW(Point3D behind, Point3D front, double eps) {
        double t = (eps - behind.w) / (front.w - behind.w);
        return new Point3D(
                behind.x + t * (front.x - behind.x),
                behind.y + t * (front.y - behind.y),
                behind.z + t * (front.z - behind.z),
                eps
        );
    }

    private boolean outOfNdc(Vec3D v) {
        return v.x < -1.2 || v.x > 1.2 || v.y < -1.2 || v.y > 1.2 || v.z < -1.2 || v.z > 1.2;
    }

    private int toScreenX(double ndcX) {
        return (int) Math.round((ndcX + 1.0) * 0.5 * (width - 1));
    }

    private int toScreenY(double ndcY) {
        return (int) Math.round((1.0 - (ndcY + 1.0) * 0.5) * (height - 1));
    }
}

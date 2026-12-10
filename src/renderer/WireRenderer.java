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
        Mat4 mvp = (solid instanceof Axes)
                ? projection.mul(view)
                : projection.mul(view.mul(solid.getModel()));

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

            drawStrictClippedEdge(a, b, color);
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
        if (!isInsideViewVolume(a) || !isInsideViewVolume(b)) {
            return Optional.empty();
        }

        Optional<Vec3D> d1 = a.dehomog();
        Optional<Vec3D> d2 = b.dehomog();
        if (d1.isEmpty() || d2.isEmpty()) {
            return Optional.empty();
        }

        Vec3D v1 = d1.get();
        Vec3D v2 = d2.get();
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

    private void drawStrictClippedEdge(Point3D a, Point3D b, int color) {
        if (!isInsideViewVolume(a) || !isInsideViewVolume(b)) {
            return;
        }

        Optional<Vec3D> d1 = a.dehomog();
        Optional<Vec3D> d2 = b.dehomog();
        if (d1.isEmpty() || d2.isEmpty()) {
            return;
        }

        Vec3D v1 = d1.get();
        Vec3D v2 = d2.get();

        lineRasterizer.rasterize(
                toScreenX(v1.x), toScreenY(v1.y),
                toScreenX(v2.x), toScreenY(v2.y),
                color
        );
    }

    private boolean isInsideViewVolume(Point3D p) {
        final double eps = 1e-6;
        if (p.w <= eps) {
            return false;
        }
        return Math.abs(p.x) <= p.w
                && Math.abs(p.y) <= p.w
                && Math.abs(p.z) <= p.w;
    }

    private int toScreenX(double ndcX) {
        return (int) Math.round((ndcX + 1.0) * 0.5 * (width - 1));
    }

    private int toScreenY(double ndcY) {
        return (int) Math.round((1.0 - (ndcY + 1.0) * 0.5) * (height - 1));
    }
}

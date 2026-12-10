package model;

import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Solid {

    protected final List<Point3D> vertexBuffer = new ArrayList<>();
    protected final List<Integer> indexBuffer = new ArrayList<>();

    protected Vec3D translation = new Vec3D(0, 0, 0);
    protected Mat4 orientation = Mat4.identity();
    protected double scaleX = 1;
    protected double scaleY = 1;
    protected double scaleZ = 1;

    protected int color;
    protected final String name;
    protected boolean transformable = true;
    protected Mat4 forcedModel;

    protected Solid(String name, int color) {
        this.name = name;
        this.color = color;
    }

    public List<Point3D> getVertexBuffer() {
        return Collections.unmodifiableList(vertexBuffer);
    }

    public List<Integer> getIndexBuffer() {
        return Collections.unmodifiableList(indexBuffer);
    }

    public Mat4 getModel() {
        if (forcedModel != null) {
            return forcedModel;
        }
        return Mat4.translate(translation.x, translation.y, translation.z)
                .mul(orientation)
                .mul(Mat4.scale(scaleX, scaleY, scaleZ));
    }

    public void setForcedModel(Mat4 model) {
        this.forcedModel = model;
    }

    public void setTranslation(double x, double y, double z) {
        translation = new Vec3D(x, y, z);
    }

    public void setOrientation(Mat4 orientation) {
        this.orientation = orientation;
    }

    public Vec3D getTranslation() {
        return translation;
    }

    public Mat4 getOrientation() {
        return orientation;
    }

    public void translate(double tx, double ty, double tz, boolean local) {
        if (!transformable) {
            return;
        }
        Vec3D delta = new Vec3D(tx, ty, tz);
        if (local) {
            delta = orientation.mulDirection(delta);
        }
        translation = translation.add(delta);
    }

    public void rotateX(double angleRad, boolean local) {
        if (!transformable) {
            return;
        }
        Mat4 r = Mat4.rotateX(angleRad);
        orientation = local ? orientation.mul(r) : r.mul(orientation);
    }

    public void rotateY(double angleRad, boolean local) {
        if (!transformable) {
            return;
        }
        Mat4 r = Mat4.rotateY(angleRad);
        orientation = local ? orientation.mul(r) : r.mul(orientation);
    }

    public void rotateZ(double angleRad, boolean local) {
        if (!transformable) {
            return;
        }
        Mat4 r = Mat4.rotateZ(angleRad);
        orientation = local ? orientation.mul(r) : r.mul(orientation);
    }

    public void scale(double factor) {
        if (!transformable || factor <= 0) {
            return;
        }
        scaleX *= factor;
        scaleY *= factor;
        scaleZ *= factor;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public boolean isTransformable() {
        return transformable;
    }

    protected void addEdge(int i, int j) {
        indexBuffer.add(i);
        indexBuffer.add(j);
    }
}

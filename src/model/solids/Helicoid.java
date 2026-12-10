package model.solids;

import model.Solid;
import transforms.Point3D;

public class Helicoid extends Solid {

    private int slicesU;
    private int slicesV;
    private double radius;
    private double pitch;
    private double phase;

    public Helicoid(int slicesU, int slicesV) {
        super("Helikoid", 0x66ffcc);
        this.slicesU = Math.max(4, slicesU);
        this.slicesV = Math.max(8, slicesV);
        this.radius = 1.4;
        this.pitch = 0.35;
        this.phase = 0;
        rebuild();
        setTranslation(-3.5, 0.2, 3.5);
    }

    public void setResolution(int slicesU, int slicesV) {
        this.slicesU = Math.max(4, slicesU);
        this.slicesV = Math.max(8, slicesV);
        rebuild();
    }

    public void setPitch(double pitch) {
        this.pitch = pitch;
        rebuild();
    }

    public void setPhase(double phase) {
        this.phase = phase;
        rebuild();
    }

    public void animate(double time) {
        this.phase = time;
        this.pitch = 0.25 + 0.2 * Math.sin(time * 0.7);
        rebuild();
    }

    public int getSlicesU() {
        return slicesU;
    }

    public int getSlicesV() {
        return slicesV;
    }

    private void rebuild() {
        vertexBuffer.clear();
        indexBuffer.clear();

        for (int i = 0; i <= slicesU; i++) {
            double u = (i / (double) slicesU) * radius;
            for (int j = 0; j <= slicesV; j++) {
                double v = (j / (double) slicesV) * (4 * Math.PI) + phase;
                double x = u * Math.cos(v);
                double y = pitch * v;
                double z = u * Math.sin(v);
                vertexBuffer.add(new Point3D(x, y - pitch * 2 * Math.PI, z));
            }
        }

        int cols = slicesV + 1;
        for (int i = 0; i < slicesU; i++) {
            for (int j = 0; j < slicesV; j++) {
                int a = i * cols + j;
                int b = a + 1;
                int c = (i + 1) * cols + j;
                int d = c + 1;
                addEdge(a, b);
                addEdge(a, c);
                addEdge(b, d);
                addEdge(c, d);
            }
        }
    }
}

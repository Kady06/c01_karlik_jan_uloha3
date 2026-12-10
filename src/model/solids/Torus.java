package model.solids;

import model.Solid;
import transforms.Point3D;

public class Torus extends Solid {

    public Torus(int segmentsMajor, int segmentsMinor) {
        super("Torus", 0xff66cc);
        segmentsMajor = Math.max(8, segmentsMajor);
        segmentsMinor = Math.max(6, segmentsMinor);

        double R = 1.2;
        double r = 0.35;

        for (int i = 0; i < segmentsMajor; i++) {
            double theta = 2 * Math.PI * i / segmentsMajor;
            double cosTheta = Math.cos(theta);
            double sinTheta = Math.sin(theta);
            for (int j = 0; j < segmentsMinor; j++) {
                double phi = 2 * Math.PI * j / segmentsMinor;
                double cosPhi = Math.cos(phi);
                double sinPhi = Math.sin(phi);
                double x = (R + r * cosPhi) * cosTheta;
                double y = r * sinPhi;
                double z = (R + r * cosPhi) * sinTheta;
                vertexBuffer.add(new Point3D(x, y, z));
            }
        }

        for (int i = 0; i < segmentsMajor; i++) {
            int iNext = (i + 1) % segmentsMajor;
            for (int j = 0; j < segmentsMinor; j++) {
                int jNext = (j + 1) % segmentsMinor;
                int current = i * segmentsMinor + j;
                int nextMinor = i * segmentsMinor + jNext;
                int nextMajor = iNext * segmentsMinor + j;
                addEdge(current, nextMinor);
                addEdge(current, nextMajor);
            }
        }

        setTranslation(3.2, 0.4, 0);
        setOrientation(transforms.Mat4.rotateX(Math.PI / 5));
    }
}

package paulevs.betternether.tree.math;

/**
 * Minimal, behaviour-compatible replacement for {@code org.joml.Vector3f}, covering the subset of
 * the JOML API the tree library (and the gloomwood feature built on it) actually uses.
 * <p>
 * JOML is not on the 1.12.2 classpath, so the tree library is ported against this class instead.
 * All mutating methods return {@code this}, exactly like JOML, and the public {@code x}/{@code y}/
 * {@code z} fields keep the call sites identical.
 */
public class Vector3f {
    public float x;
    public float y;
    public float z;

    public Vector3f() {
        this(0.0F, 0.0F, 0.0F);
    }

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3f(Vector3f v) {
        this(v.x, v.y, v.z);
    }

    public Vector3f(float scalar) {
        this(scalar, scalar, scalar);
    }

    public Vector3f set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public Vector3f set(Vector3f v) {
        return set(v.x, v.y, v.z);
    }

    public Vector3f set(float scalar) {
        return set(scalar, scalar, scalar);
    }

    public Vector3f zero() {
        return set(0.0F, 0.0F, 0.0F);
    }

    public Vector3f add(float x, float y, float z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    public Vector3f add(Vector3f v) {
        return add(v.x, v.y, v.z);
    }

    public Vector3f sub(float x, float y, float z) {
        this.x -= x;
        this.y -= y;
        this.z -= z;
        return this;
    }

    public Vector3f sub(Vector3f v) {
        return sub(v.x, v.y, v.z);
    }

    public Vector3f mul(float scalar) {
        this.x *= scalar;
        this.y *= scalar;
        this.z *= scalar;
        return this;
    }

    public Vector3f mul(float x, float y, float z) {
        this.x *= x;
        this.y *= y;
        this.z *= z;
        return this;
    }

    public Vector3f mul(Vector3f v) {
        return mul(v.x, v.y, v.z);
    }

    public Vector3f div(float scalar) {
        final float inv = 1.0F / scalar;
        this.x *= inv;
        this.y *= inv;
        this.z *= inv;
        return this;
    }

    public Vector3f div(float x, float y, float z) {
        this.x /= x;
        this.y /= y;
        this.z /= z;
        return this;
    }

    public Vector3f div(Vector3f v) {
        return div(v.x, v.y, v.z);
    }

    public Vector3f negate() {
        return set(-x, -y, -z);
    }

    public float dot(Vector3f v) {
        return x * v.x + y * v.y + z * v.z;
    }

    public Vector3f cross(Vector3f v) {
        return cross(v.x, v.y, v.z);
    }

    public Vector3f cross(float vx, float vy, float vz) {
        final float nx = y * vz - z * vy;
        final float ny = z * vx - x * vz;
        final float nz = x * vy - y * vx;
        return set(nx, ny, nz);
    }

    public float lengthSquared() {
        return x * x + y * y + z * z;
    }

    public float length() {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public Vector3f normalize() {
        return div(length());
    }

    public float distanceSquared(Vector3f v) {
        final float dx = x - v.x;
        final float dy = y - v.y;
        final float dz = z - v.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public float distance(Vector3f v) {
        return (float) Math.sqrt(distanceSquared(v));
    }

    public Vector3f lerp(Vector3f other, float t) {
        this.x = this.x + (other.x - this.x) * t;
        this.y = this.y + (other.y - this.y) * t;
        this.z = this.z + (other.z - this.z) * t;
        return this;
    }

    public Vector3f rotateX(float angle) {
        final float sin = (float) Math.sin(angle);
        final float cos = (float) Math.cos(angle);
        final float ry = y * cos - z * sin;
        final float rz = y * sin + z * cos;
        this.y = ry;
        this.z = rz;
        return this;
    }

    public Vector3f rotateY(float angle) {
        final float sin = (float) Math.sin(angle);
        final float cos = (float) Math.cos(angle);
        final float rx = x * cos + z * sin;
        final float rz = z * cos - x * sin;
        this.x = rx;
        this.z = rz;
        return this;
    }

    public Vector3f rotateZ(float angle) {
        final float sin = (float) Math.sin(angle);
        final float cos = (float) Math.cos(angle);
        final float rx = x * cos - y * sin;
        final float ry = x * sin + y * cos;
        this.x = rx;
        this.y = ry;
        return this;
    }

    /**
     * Rotates this vector around the given axis by {@code angle} radians (right-handed).
     */
    public Vector3f rotate(float angle, float axisX, float axisY, float axisZ) {
        float len = (float) Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
        if (len == 0.0F) return this;
        final float ax = axisX / len;
        final float ay = axisY / len;
        final float az = axisZ / len;
        final float sin = (float) Math.sin(angle);
        final float cos = (float) Math.cos(angle);
        final float t = 1.0F - cos;
        final float rx = x * (t * ax * ax + cos) + y * (t * ax * ay - sin * az) + z * (t * ax * az + sin * ay);
        final float ry = x * (t * ax * ay + sin * az) + y * (t * ay * ay + cos) + z * (t * ay * az - sin * ax);
        final float rz = x * (t * ax * az - sin * ay) + y * (t * ay * az + sin * ax) + z * (t * az * az + cos);
        return set(rx, ry, rz);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vector3f)) return false;
        final Vector3f other = (Vector3f) o;
        return Float.floatToIntBits(x) == Float.floatToIntBits(other.x)
                && Float.floatToIntBits(y) == Float.floatToIntBits(other.y)
                && Float.floatToIntBits(z) == Float.floatToIntBits(other.z);
    }

    @Override
    public int hashCode() {
        int result = Float.floatToIntBits(x);
        result = 31 * result + Float.floatToIntBits(y);
        result = 31 * result + Float.floatToIntBits(z);
        return result;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }
}

package backend;

import java.util.ArrayList;

/**
 * A class which represents a vector with 3 components as well as most of its typical operations.
 */
public class Vector3{
    public final double x;
    public final double y;
    public final double z;

    /**
     * Create a new vector at the origin
     */
    public Vector3(){
        this(0,0,0); //previously allocated a separate, discarded Vector3 instead of initializing this one
    }

    /**
     * Create a new vector at specified coordinates
     * @param x the x
     * @param y the y
     * @param z the z
     */
    public Vector3(double x, double y, double z){
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /**
     * Sum the components of this vector
     * @return the sum of the components of this vector.
     */
    public double sum(){
        return this.x+this.y+this.z;
    }

    /**
     * Multiply this Vector3 component wise by another Vector3.
     * @param other the other Vector3.
     * @return the new vector
     */
    public Vector3 multiply(Vector3 other){
        return new Vector3(this.x * other.x, this.y * other.y, this.z * other.z);
    }

    /**
     * Multiply this Vector3 by a factor.
     * @param scalar the factor to multiply by
     * @return the new vector
     */
    public Vector3 multiply(double scalar){
        return new Vector3(this.x * scalar, this.y * scalar, this.z * scalar);
    }

    /**
     * Divide this Vector3 component wise by another Vector3.
     * @param other the other Vector3.
     * @return the new vector
     */
    public Vector3 divide(Vector3 other){
        if (other.x == 0 || other.y == 0 || other.z == 0){
            throw new IllegalStateException("no noo divide by zero");
        }
        return new Vector3(this.x / other.x, this.y / other.y, this.z / other.z);
    }

    /**
     * Divide this Vector3 by a factor.
     * @param scalar the factor to divide by
     * @return the new vector
     */
    public Vector3 divide(double scalar){
        if (scalar == 0){
            throw new IllegalStateException("no noo divide by zero");
        }
        return new Vector3(this.x / scalar, this.y / scalar, this.z / scalar);
    }

    /**
     * adds another vector or scalar to this
     * @param other the vector or scalar to add
     * @return the new vector
     */
    public Vector3 add(Vector3 other){
        return new Vector3(this.x + other.x, this.y + other.y, this.z + other.z);
    }
    public Vector3 add(double scalar){
        return new Vector3(this.x + scalar, this.y + scalar, this.z + scalar);
    }

    //subtracts another vector or scalar from this
    public Vector3 subtract(Vector3 other){
        return new Vector3(this.x - other.x, this.y - other.y, this.z - other.z);
    }
    public Vector3 subtract(double scalar){
        return new Vector3(this.x - scalar, this.y - scalar, this.z - scalar);
    }

    /**
     * Get the magnitude of this Vector3.
     * @return The magnitude of this Vector3.
     */
    public double magnitude(){
        return Math.sqrt(Math.pow(this.x, 2) + Math.pow(this.y, 2) + Math.pow(this.z , 2));
    }

    /**
     * Get the dot product between this Vector3 and the other Vector#.
     * @param other the other Vector3.
     * @return The dot product of this Vector3 and the other Vector3.
     */
    public double dot(Vector3 other){
        return this.x * other.x + this.y * other.y + this.z * other.z;
    }

    /**
     * Get the distance between this and the other vector3 object representing points
     * @param other the other point
     * @return the distance between this vector3 and the other vector3 representing points
     */
    public double distance(Vector3 other) {return line(other).magnitude();}

    /**
     * Create a line to another point, originating from this Vector3. Assumes both Vector3s are points.
     * @param other the point to draw a line to
     * @return a Vector3 with magnitude and direction that represents a line from the position of the caller to the other Vector3 position.
     */
    public Vector3 line(Vector3 other) {return new Vector3(other.x-this.x, other.y-this.y, other.z-this.z);}

    /**
     * Return the direction of this vector as a unit vector.
     * @return a unit vector representing this vector's direction.
     */
    public Vector3 normalized() {
        double magnitude = magnitude();
        if(magnitude == 0) return new Vector3(0, 0, 0);
        return new Vector3(this.x / magnitude, this.y / magnitude, this.z / magnitude);
    }

    /**
     * Rotates a Vector3 around (0,0) on the (x,y) plane.
     * @param orientation The angle, in degrees, to rotate by.
     * @return A new Vector3 which represents the caller rotated.
     */
    public Vector3 rotate2D(double orientation) {
        double radians = Math.toRadians(orientation);
        return new Vector3(
                this.x * Math.cos(radians) - this.y * Math.sin(radians),
                this.x * Math.sin(radians) + this.y * Math.cos(radians),
                this.z
                );
    }

    /**
     * Rotates a Vector3 around (0,0) on the (x,y) plane.
     * @param orientation The angle, in degrees, to anti rotate by.
     * @return A new Vector3 which represents the caller rotated.
     */
    public Vector3 unrotate2D(double orientation) {
        double radians = Math.toRadians(orientation);
        return new Vector3(
                this.x * Math.cos(radians) + this.y * Math.sin(radians),
                this.x * Math.sin(radians) * -1 + this.y * Math.cos(radians),
                this.z
        );
    }

    /**
     * makes a new vector3 with the same values as this one.
     * @return A new Vector3 with the same values.
     */
    public Vector3 copy(){
        return new Vector3(this.x, this.y, this.z);
    }

    /**
     * Ensures that the given vector's components are within the parameter vector components' range.
     * @param minimum the vector with the lowest allowed values for each component
     * @param maximum the vector with the highest allowed values for each component
     * @return a vector3 clamped to the minimum and maximum values, with each component acting independently.
     */
    public Vector3 clamp(Vector3 minimum, Vector3 maximum) {
        Vector3 vector = new Vector3(
                this.x < minimum.x ? minimum.x : Math.min(this.x, maximum.x),
                this.y < minimum.y ? minimum.y : Math.min(this.y, maximum.y),
                this.z < minimum.z ? minimum.z : Math.min(this.z, maximum.z)
        );

        return vector;
    }

    /**
     * Ensures that the given vector's components are within the parameter range.
     * @param minimum  the lowest allowed value for each component
     * @param maximum the highest allowed value for each component
     * @return a vector3 clamped to the minimum and maximum values for all components.
     */
    public Vector3 clamp(double minimum, double maximum) {
        Vector3 vector = new Vector3(
                this.x < minimum ? minimum : Math.min(this.x, maximum),
                this.y < minimum ? minimum : Math.min(this.y, maximum),
                this.z < minimum ? minimum : Math.min(this.z, maximum)
        );

        return vector;
    }

    /**
     * Ensures that the given vector's magnitude is not greater than a certain value.
     * @param magnitude the highest allowed magnitude. May have unexpected behavior for negative magnitudes.
     * @return a vector3 clamped to the magnitude given.
     */
    public Vector3 clamp(double magnitude) {
        return this.magnitude() < magnitude ? this : this.normalized().multiply(magnitude);
    }

    /**
     * Make Vector3 print out as coordinates instead of a pointer to memory.
     * @return a string representation of the Vector3 as a point in 3D coordinates.
     */
    @Override
    public String toString(){
        return "(" + x + ", " + y + ", " + z + ")";
    }

    /**
     * Compare two Vector3s for value equality.
     * @param other The other Vector3 to compare to
     * @return whether the values in each vector are exactly the same.
     */
    public boolean equals(Vector3 other){
        return(
            this.x == other.x &&
            this.y == other.y &&
            this.z == other.z
        );
    }
}

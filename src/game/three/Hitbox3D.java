package game.three;

import org.joml.*;

import java.lang.Math;

public class Hitbox3D
{
	public Vector3f pos, rot, offset;
	public float w, h, d;
	
	public Hitbox3D(Vector3f pos, Vector3f offset, Vector3f rot, float w, float h, float d)
	{
		this.pos = pos;
		this.offset = offset;
		this.rot = rot;
		this.w = w;
		this.h = h;
		this.d = d;
	}
	
	public boolean colliding(Hitbox3D other)
	{
		// Convert euler angles to quaternions
		Quaternionf quat1 = new Quaternionf().rotateXYZ(this.rot.x, this.rot.y, this.rot.z);
		Quaternionf quat2 = new Quaternionf().rotateXYZ(other.rot.x, other.rot.y, other.rot.z);
		
		// Half-extents
		float[] hExt1 = {this.w / 2, this.h / 2, this.d / 2}, hExt2 = {other.w / 2, other.h / 2, other.d / 2};
		
		// Face normals
		Vector3f[] fnorms1 = {
			new Vector3f(1, 0, 0).rotate(quat1),
			new Vector3f(0, 1, 0).rotate(quat1),
			new Vector3f(0, 0, 1).rotate(quat1)
		};
		Vector3f[] fnorms2 = {
			new Vector3f(1, 0, 0).rotate(quat2),
			new Vector3f(0, 1, 0).rotate(quat2),
			new Vector3f(0, 0, 1).rotate(quat2)
		};
		
		// Delta position
		Vector3f deltaPos = new Vector3f(this.pos).sub(other.pos);
		
		// Go go gadget SAT
		for (byte i = 0; i < 15; i++)
		{
			Vector3f axisLine;
			if (i < 3)
				axisLine = fnorms1[i]; // Face normals of this
			else if (i < 6)
				axisLine = fnorms2[i - 3]; // Face normals of other
			else
			{
				axisLine = new Vector3f().cross(fnorms1[(i - 6) / 3], fnorms2[(i - 6) % 3]); // Edge cross products
				if (axisLine.lengthSquared() < 1e-8f) continue; // Skip parallel edges (near-zero values)
			}
		
			float radius1 = (
				hExt1[0] * Math.abs(fnorms1[0].dot(axisLine))
				+ hExt1[1] * Math.abs(fnorms1[1].dot(axisLine))
				+ hExt1[2] * Math.abs(fnorms1[2].dot(axisLine))
			);
			float radius2 = (
				hExt2[0] * Math.abs(fnorms2[0].dot(axisLine))
				+ hExt2[1] * Math.abs(fnorms2[1].dot(axisLine))
				+ hExt2[2] * Math.abs(fnorms2[2].dot(axisLine))
			);
			
			// Return false if a disjoint (gap) is found
			if (Math.abs(deltaPos.dot(axisLine)) > radius1 + radius2) return false;
		}
		
		// Return true when no gaps are found, indicating collision
		return true;
	}
}
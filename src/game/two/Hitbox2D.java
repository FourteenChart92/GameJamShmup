package game.two;

import org.joml.*;

import java.lang.Math;

public class Hitbox2D
{
	public Vector2f pos, offset;
	public float w, h, r;
	
	public Hitbox2D(Vector2f pos, Vector2f offset, float r, float w, float h)
	{
		this.pos = pos;
		this.offset = offset;
		this.r = r;
		this.w = w;
		this.h = h;
	}
	
	public boolean colliding(Hitbox2D other)
	{
		Vector2f[] hit1 = this.worldCorners();
		Vector2f[] hit2 = other.worldCorners();
		
		return !sepAxis(hit1, hit2) && !sepAxis(hit2, hit1);
	}
	
	private Vector2f[] worldCorners()
	{
		Vector2f[] out = new Vector2f[4]; // A square has 4 corners
		
		Matrix3x2f mat = new Matrix3x2f().translate(pos.x, pos.y).rotate(r);
		
		// Define the corners of the hitbox
		float hw = w / 2;
		float hh = h / 2;
		float[] px = {-hw, hw, hw, -hw};
		float[] py = {-hh, -hh, hh, hh};
		
		Vector2f vec = new Vector2f();
		
		// Transform 
		for (byte i = 0; i < 4; i++)
		{
			vec.set(px[i], py[i]);
			out[i] = new Vector2f(mat.transformPosition(vec));
		}
		
		return out;
	}
	
	// Check for separating axes
	private boolean sepAxis(Vector2f[] pgon, Vector2f[] other)
	{
		for (int i = 0; i < 4; i++)
		{
			
			// Next index (loop at #4, not to be confused with %)
			int ni = (i + 1) & 3;
			
			// Edge vectors
			float ex = pgon[ni].x - pgon[i].x, ey = pgon[ni].y - pgon[i].y;
			
			// Edge normal
			float nx = ey, ny = -ex;
			
			// Minimum values
			float min1 = Float.MAX_VALUE, min2 = Float.MAX_VALUE;
			float max1 = Float.MIN_VALUE, max2 = Float.MIN_VALUE;
			
			// Project verticies of both polygons onto the normal
			for (Vector2f vec : pgon)
			{
				float proj = vec.x * nx + vec.y * ny;
				min1 = Math.min(min1, proj);
				max1 = Math.max(max1, proj);
			}
			for (Vector2f vec : other)
			{
				float proj = vec.x * nx + vec.y * ny;
				min2 = Math.min(min2, proj);
				max2 = Math.max(max2, proj);
			}
			
			// Return true for separating axis
			if (max1 < min2 || max2 < min1)
				return true;
			
		}
		
		return false;
	}
}
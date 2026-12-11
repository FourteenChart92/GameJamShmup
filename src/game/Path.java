package game;

import org.joml.*;

public abstract class Path
{
	protected double t;
	
	public Path()
	{
		t = 0.0;
	}
	
	public abstract void getTime(Vector3f pos, Vector3f rot, double dt);
	
	public void updateT(double dt)
	{
		t += dt;
	}
	
	public double getT() { return t; }
}
package game;

import org.joml.*;

public abstract class Path
{
	double t;
	
	public abstract void getTime(Vector3f pos, Vector3f rot);
	
	public void updateT(double dt)
	{
		t += dt;
	}
}